package app.rpkindwords.data

import android.content.Context
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Liefert den Rohtext einer Inhaltsdatei oder null, wenn sie fehlt. */
fun interface ContentSource {
    fun read(language: String): String?
}

class AssetContentSource(private val context: Context) : ContentSource {
    override fun read(language: String): String? = try {
        context.assets.open("messages/messages_$language.json").bufferedReader().use { it.readText() }
    } catch (_: Exception) {
        null
    }
}

/** Anteil der Vorschläge, die bevorzugt aus den Favoriten kommen. */
object FavoriteBias {
    const val SHARE = 0.4
    fun preferFavorite(roll: Double): Boolean = roll < SHARE
}

class MessageRepository(
    private val dao: MessageDao,
    private val settings: SettingsRepository,
    private val source: ContentSource,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val seedMutex = Mutex()

    private val _newByLang = MutableStateFlow<Map<String, Int>>(emptyMap())

    /** Anzahl der per Abruf neu hinzugekommenen Sätze je Sprache, bis die Oberfläche sie angezeigt hat (nur im Speicher). */
    val newByLang: StateFlow<Map<String, Int>> = _newByLang

    fun consumeNew(lang: String) = _newByLang.update { it - lang }

    /** Idempotent: gleicht alle unterstützten Sprachen mit den gebündelten Dateien ab. Fehlende Dateien werden toleriert. */
    suspend fun ensureSeeded() = seedMutex.withLock {
        withContext(Dispatchers.IO) {
            for (lang in Languages.supported) {
                val file = source.read(lang)?.let { ContentParser.parse(it) } ?: continue
                if (file.language != lang) continue
                applyIfNewer(lang, file)
            }
        }
    }

    /**
     * Holt neuere Sätze aus Supabase (Update-Kanal über den gebündelten Dateien), höchstens einmal pro Tag.
     * Jeder Fehler (kein Netz, Timeout, unvollständig, unplausibel) lässt den Bestand unverändert; die nächste Prüfung folgt später.
     * @return true, wenn Inhalte geändert wurden
     */
    suspend fun refreshFromRemote(api: RemoteApi): Boolean = seedMutex.withLock {
        withContext(Dispatchers.IO) {
            if (!settings.shouldCheckRemote(clock())) return@withContext false
            var changed = false
            var allReached = true
            for (lang in Languages.supported) {
                val installed = settings.contentVersion(lang)
                val version = RemoteContent.parseVersion(api.get("content_version?language=eq.$lang&select=version"))
                if (version == null) { allReached = false; continue }
                if (version <= installed) continue
                val file = RemoteContent.fetch(api, lang, installed)
                if (file == null || !RemoteContent.plausible(dao.bundledForLanguage(lang).size, file.items.size)) {
                    allReached = false
                    continue
                }
                val inserted = applyIfNewer(lang, file)
                if (inserted != null) {
                    changed = true
                    if (inserted > 0) _newByLang.update { it + (lang to (it[lang] ?: 0) + inserted) }
                }
            }
            if (allReached) settings.markRemoteChecked(clock())
            changed
        }
    }

    /** @return null, wenn nichts zu tun war; sonst die Zahl der neu eingefügten Sätze. */
    private suspend fun applyIfNewer(lang: String, file: ContentFile): Int? {
        if (!ContentSync.needsSync(settings.contentVersion(lang), file)) return null
        val plan = ContentSync.plan(dao.bundledForLanguage(lang), dao.userIds().toSet(), file, clock())
        if (plan.deleteIds.isNotEmpty()) dao.deleteByIds(plan.deleteIds)
        if (plan.updates.isNotEmpty()) dao.updateAll(plan.updates)
        if (plan.inserts.isNotEmpty()) dao.insertAll(plan.inserts)
        settings.setContentVersion(lang, file.version)
        return plan.inserts.size
    }

    /**
     * Zufälliger Vorschlag. Favoriten werden bevorzugt: in [FavoriteBias.SHARE] der Fälle kommt – falls vorhanden –
     * ein Favorit (passend zu Sprache/Kategorie), sonst ein beliebiger Satz. Die zuletzt gezeigten
     * [LearningState.NO_REPEAT] Sätze werden fest ausgeschlossen; nur wenn dadurch nichts übrig bleibt (sehr kleine Auswahl),
     * gilt die Sperre nicht, damit immer ein Satz erscheint.
     */
    suspend fun random(
        language: String,
        category: String?,
        excludeId: String?,
        roll: Double = Random.nextDouble(),
        rng: Random = Random.Default,
    ): MessageEntity? {
        val exclude = excludeId ?: ""
        val learning = settings.learning()
        val recent = learning.recentIds(LearningState.NO_REPEAT)
        if (FavoriteBias.preferFavorite(roll)) {
            dao.favoriteCandidates(language, category, exclude).filter { it.id !in recent }.randomOrNull(rng)?.let { return it }
        }
        val all = dao.candidates(language, category, exclude)
        val fresh = all.filter { it.id !in recent }
        // Sonst: passend zum Stil der eigenen Sätze gewichtet (ohne eigene Sätze: gleichverteilt)
        val now = clock()
        return StyleMatcher.pick(fresh.ifEmpty { all }, tasteProfile(), rng, extraWeight = { learning.weight(it.id, it.category, now) }) { it.text }
    }

    /** Geschmacksprofil für die Auswahl: eigene Sätze plus als Favorit gemerkte Sätze (beides lokal). */
    suspend fun tasteProfile(): StyleProfile = StyleProfile.from(dao.userTexts() + dao.bundledFavoriteTexts())

    suspend fun recordShown(id: String) = settings.updateLearning { it.shown(id, clock()) }
    suspend fun recordPositive(id: String) = settings.updateLearning { it.positive(id) }
    suspend fun recordSkipped(id: String) = settings.updateLearning { it.skipped(id) }

    /** Stilprofil aus allen eigenen Sätzen (lokal berechnet). */
    suspend fun styleProfile(): StyleProfile = StyleProfile.from(dao.userTexts())

    /** Passt einen vorgeschlagenen Satz dem Satzende-Stil der eigenen Sätze an; eigene Sätze bleiben unverändert. */
    fun styled(message: MessageEntity, profile: StyleProfile): MessageEntity =
        if (message.source == Source.USER) message else message.copy(text = StyleAdapter.adapt(message.text, profile))

    fun observe(id: String): Flow<MessageEntity?> = dao.observe(id)
    fun favorites(): Flow<List<MessageEntity>> = dao.observeFavorites()
    fun userMessages(): Flow<List<MessageEntity>> = dao.observeUserMessages()

    suspend fun setFavorite(id: String, favorite: Boolean) = dao.setFavorite(id, favorite)
    suspend fun isFavorite(id: String): Boolean = dao.get(id)?.favorite == true

    suspend fun addUser(language: String, text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        dao.insertAll(listOf(MessageEntity("user-${UUID.randomUUID()}", language, CATEGORY_CUSTOM, t, Source.USER, false, false, clock())))
    }

    suspend fun editUser(id: String, text: String) {
        val t = text.trim()
        val old = dao.get(id) ?: return
        if (old.source != Source.USER || t.isEmpty()) return
        dao.updateAll(listOf(old.copy(text = t, updatedAt = clock())))
    }

    suspend fun deleteUser(id: String) = dao.deleteUser(id)

    /** Eigene Sätze und Favoriten für das Backup; Einstellungen ergänzt der Aufrufer. */
    suspend fun backupContent(): Pair<List<BackupCustom>, List<String>> =
        dao.allUser().map { BackupCustom(it.language, it.text, it.favorite) } to dao.bundledFavoriteIds()

    /** Fügt Backup-Inhalte hinzu (löscht nichts, überspringt vorhandene eigene Sätze). Ergebnis: (neue Sätze, gesetzte Favoriten). */
    suspend fun restoreContent(custom: List<BackupCustom>, favorites: List<String>): Pair<Int, Int> {
        val existing = dao.allUser().map { it.language to it.text }.toMutableSet()
        val now = clock()
        val fresh = custom.filter { existing.add(it.language to it.text) }
            .map { MessageEntity("user-${UUID.randomUUID()}", it.language, CATEGORY_CUSTOM, it.text, Source.USER, it.favorite, false, now) }
        if (fresh.isNotEmpty()) dao.insertAll(fresh)
        var favs = fresh.count { it.favorite }
        for (id in favorites) {
            val m = dao.get(id) ?: continue
            if (m.source == Source.BUNDLED && !m.favorite) { dao.setFavorite(id, true); favs++ }
        }
        return fresh.size to favs
    }

    companion object {
        const val CATEGORY_CUSTOM = "custom"
        val categories = listOf(
            "love", "appreciation", "morning", "goodnight", "encouragement",
            "missyou", "compliment", "humor", "thanks", "apology", "emoji", "ascii",
        )
    }
}
