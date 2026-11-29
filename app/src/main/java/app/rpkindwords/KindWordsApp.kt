package app.rpkindwords

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.room.Room
import app.rpkindwords.data.AppDatabase
import app.rpkindwords.data.AssetContentSource
import app.rpkindwords.data.MessageRepository
import app.rpkindwords.data.SettingsRepository
import app.rpkindwords.reminder.ReminderScheduler
import app.rpkindwords.reminder.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class KindWordsApp : Application() {
    lateinit var settings: SettingsRepository
        private set
    lateinit var messages: MessageRepository
    lateinit var kiko: app.rpkindwords.data.KikoRepository
        private set
    lateinit var translation: app.rpkindwords.translate.TranslationService
        private set
    lateinit var ads: app.rpkindwords.ads.AdsConsent
        private set
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "kindwords.db")
            .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3)
            .build()
        settings = SettingsRepository(this)
        kiko = app.rpkindwords.data.KikoRepository(db.kikoDao())
        messages = MessageRepository(db.messageDao(), settings, AssetContentSource(this))
        translation = app.rpkindwords.translate.TranslationService(this, settings)
        ads = app.rpkindwords.ads.AdsConsent(this)
        NotificationHelper.createChannel(this)
        appScope.launch {
            messages.ensureSeeded()
            runCatching { kiko.tick() } // Offline-Fortschritt nur aus der Zeitdifferenz
            // Update-Kanal: neue Sätze aus Supabase (höchstens einmal pro Tag, Fehler lassen den Bestand unberührt).
            launch {
                val api = app.rpkindwords.data.SupabaseApi(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_KEY)
                val changed = runCatching { messages.refreshFromRemote(api) }.getOrDefault(false)
                if (changed) {
                    runCatching { app.rpkindwords.widget.KindWordsWidget().updateAll(this@KindWordsApp) }
                    app.rpkindwords.widget.WidgetRefresh.notifyChanged()
                }
            }
            // Widgets neu zeichnen: beim Start (neuer Tag, geänderte Inhalte) und bei jedem Sprachwechsel in der App.
            // Ohne Widgets kostet das fast nichts.
            launch {
                settings.contentLanguageOverride.distinctUntilChanged().collect {
                    runCatching { app.rpkindwords.widget.KindWordsWidget().updateAll(this@KindWordsApp) }
                    app.rpkindwords.widget.WidgetRefresh.notifyChanged()
                }
            }
            // Kiko im Widget: bei Stufen- oder Serienwechsel neu zeichnen (Größe wächst mit der Stufe, Flamme zeigt die Serie).
            launch {
                kiko.state.map { it.level to it.streakDays }.distinctUntilChanged().collect {
                    runCatching { app.rpkindwords.widget.KindWordsWidget().updateAll(this@KindWordsApp) }
                    app.rpkindwords.widget.WidgetRefresh.notifyChanged()
                }
            }
            // Plan sicherstellen, aber einen vorhandenen (ggf. gerade laufenden) Auftrag NICHT ersetzen:
            // Startet WorkManager den Prozess für einen fälligen Worker, würde REPLACE ihn sofort abbrechen.
            ReminderScheduler.reschedule(this@KindWordsApp, settings.reminder.first(), replace = false)
        }
    }
}
