package app.rpkindwords.widget

import app.rpkindwords.data.MessageRepository

/** Gespeicherter Zustand eines Widgets (je Widget-ID). */
data class WidgetData(
    val category: String? = null,
    val messageId: String = "",
    val text: String = "",
    val lang: String = "",
    val epochDay: Long = -1L,
)

/** Reine Regeln für das Widget (ohne Android), getestet in WidgetRulesTest. */
object WidgetRules {
    /** Nur bekannte Kategorien; alles andere bedeutet "alle". */
    fun sanitizeCategory(category: String?): String? = category?.takeIf { it in MessageRepository.categories }

    /** Neuer Satz nötig: noch keiner, neuer Kalendertag oder andere Inhaltssprache. */
    fun needsNewSentence(data: WidgetData, todayEpochDay: Long, lang: String): Boolean =
        data.text.isBlank() || data.epochDay != todayEpochDay || data.lang != lang

    /** Kikos Größe im Widget: wächst mit der Stufe von 75 % bis 100 % (Stufe 0 bleibt gut sichtbar, die Bilder sind klein). */
    fun kikoScale(level: Int, maxLevel: Int): Float =
        if (maxLevel <= 0) 1f else 0.75f + 0.25f * level.coerceIn(0, maxLevel) / maxLevel

    /** Pose von Kiko: wechselt höchstens alle 8 Stunden (3 Zeitfenster pro Tag), ohne zusätzlichen Speicher. */
    fun kikoPoseIndex(epochDay: Long, hourOfDay: Int, poseCount: Int): Int {
        if (poseCount <= 0) return 0
        val slot = epochDay * 3 + hourOfDay.coerceIn(0, 23) / 8
        return Math.floorMod(slot, poseCount.toLong()).toInt()
    }
}
