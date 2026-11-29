package app.rpkindwords.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Ereignisse, die Kiko wachsen lassen. */
enum class KikoEvent(val xp: Int, val dailyCap: Int) {
    SHARE(xp = 5, dailyCap = 3),
    FAVORITE(xp = 3, dailyCap = 3),
    REMINDER(xp = 4, dailyCap = 1),
}

/** Kikos Zustand (genau eine Zeile, id = 1). Alles lokal. */
@Entity(tableName = "kiko_state")
data class KikoEntity(
    @PrimaryKey val id: Int = 1,
    val level: Int = 0,
    val xp: Int = 0,
    /** Zeitpunkt (ms) der letzten Offline-Berechnung. 0 = noch nie. */
    val lastTickMillis: Long = 0L,
    /** Kalendertag (Epoch-Day, Ortszeit) der letzten Aktion; 0 = nie. */
    val actionDay: Long = 0L,
    val shareToday: Int = 0,
    val favoriteToday: Int = 0,
    val reminderToday: Int = 0,
    /** Tage in Folge (0..4) im laufenden 5-Tage-Zyklus; nach dem Bonus wieder 0. */
    @ColumnInfo(defaultValue = "0") val streakDays: Int = 0,
    /** Kalendertag (Epoch-Day) des zuletzt gezählten Tages; 0 = nie. */
    @ColumnInfo(defaultValue = "0") val lastStreakDay: Long = 0L,
    /** Gnadentag in diesem Zyklus schon genutzt. */
    @ColumnInfo(defaultValue = "0") val graceUsed: Boolean = false,
)

@Dao
interface KikoDao {
    @Query("SELECT * FROM kiko_state WHERE id = 1")
    fun observe(): Flow<KikoEntity?>

    @Query("SELECT * FROM kiko_state WHERE id = 1")
    suspend fun get(): KikoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(state: KikoEntity)
}

/** Reine Regeln (ohne Android) für Wachstum und Offline-Fortschritt. */
object KikoRules {
    /** Gesamt-XP, ab der die Stufe erreicht ist (Index = Stufe). */
    val thresholds = intArrayOf(0, 15, 40, 80, 140, 220, 320, 450)
    val maxLevel = thresholds.size - 1

    /** Offline: 1 XP je volle 6 h seit dem letzten Start, höchstens 4 je Start. */
    const val PASSIVE_HOURS_PER_XP = 6
    const val PASSIVE_MAX_XP = 4

    /** Serie: nach 5 gezählten Tagen in Folge einmalig Bonus-XP; ein verpasster Tag je Zyklus ist verziehen. */
    const val STREAK_DAYS = 5
    const val STREAK_BONUS_XP = 10

    fun levelFor(xp: Int): Int = thresholds.indexOfLast { xp >= it }.coerceAtLeast(0)

    /** Fortschritt 0..1 innerhalb der aktuellen Stufe (auf der letzten Stufe immer 1). */
    fun progress(level: Int, xp: Int): Float {
        if (level >= maxLevel) return 1f
        val from = thresholds[level]
        val to = thresholds[level + 1]
        return ((xp - from).toFloat() / (to - from)).coerceIn(0f, 1f)
    }

    private fun withDay(s: KikoEntity, day: Long): KikoEntity =
        if (s.actionDay == day) s else s.copy(actionDay = day, shareToday = 0, favoriteToday = 0, reminderToday = 0)

    private fun todayCount(s: KikoEntity, e: KikoEvent) = when (e) {
        KikoEvent.SHARE -> s.shareToday
        KikoEvent.FAVORITE -> s.favoriteToday
        KikoEvent.REMINDER -> s.reminderToday
    }

    private fun addXp(s: KikoEntity, gained: Int): KikoEntity {
        val xp = (s.xp + gained).coerceAtMost(thresholds[maxLevel])
        return s.copy(xp = xp, level = levelFor(xp))
    }

    /**
     * Zählt [day] für die Serie (höchstens einmal je Tag; zurückgestellte Uhr zählt nicht).
     * Lücke 1 Tag = weiter, Lücke 2 Tage = Gnadentag (einmal je Zyklus), sonst Neustart bei 1.
     */
    private fun withStreak(s: KikoEntity, day: Long): KikoEntity {
        if (day <= s.lastStreakDay) return s
        val gap = day - s.lastStreakDay
        val continues = s.lastStreakDay > 0L && (gap == 1L || (gap == 2L && !s.graceUsed))
        val days = if (continues) s.streakDays + 1 else 1
        val grace = if (continues) s.graceUsed || gap == 2L else false
        val counted = s.copy(streakDays = days, lastStreakDay = day, graceUsed = grace)
        return if (days >= STREAK_DAYS) {
            addXp(counted.copy(streakDays = 0, graceUsed = false), STREAK_BONUS_XP)
        } else counted
    }

    /** Ereignis verbuchen; über der Tagesgrenze des Typs gibt es nichts (kein Farmen). */
    fun apply(s: KikoEntity, e: KikoEvent, day: Long): KikoEntity {
        val d = withStreak(withDay(s, day), day)
        if (todayCount(d, e) >= e.dailyCap) return d
        val counted = when (e) {
            KikoEvent.SHARE -> d.copy(shareToday = d.shareToday + 1)
            KikoEvent.FAVORITE -> d.copy(favoriteToday = d.favoriteToday + 1)
            KikoEvent.REMINDER -> d.copy(reminderToday = d.reminderToday + 1)
        }
        return addXp(counted, e.xp)
    }

    /** Import: Kiko wird nie zurückgesetzt, nur auf den höheren Stand gehoben. */
    fun restore(s: KikoEntity, xp: Int, nowMillis: Long): KikoEntity {
        val target = xp.coerceIn(0, thresholds[maxLevel])
        val lastTick = if (s.lastTickMillis <= 0L) nowMillis else s.lastTickMillis
        if (target <= s.xp) return s.copy(lastTickMillis = lastTick)
        return s.copy(xp = target, level = levelFor(target), lastTickMillis = lastTick)
    }

    /**
     * Offline-Fortschritt aus der Zeitdifferenz beim Start. Erster Start und zurückgestellte Uhr
     * setzen nur den Zeitstempel (kein XP).
     */
    fun tick(s: KikoEntity, nowMillis: Long): KikoEntity {
        if (s.lastTickMillis <= 0L || nowMillis < s.lastTickMillis) return s.copy(lastTickMillis = nowMillis)
        val hours = (nowMillis - s.lastTickMillis) / 3_600_000L
        val gained = (hours / PASSIVE_HOURS_PER_XP).toInt().coerceIn(0, PASSIVE_MAX_XP)
        // Zeitstempel nur vorrücken, wenn XP vergeben wurde, sonst ginge Teilzeit verloren.
        val next = if (gained > 0) s.copy(lastTickMillis = nowMillis) else s
        return addXp(next, gained)
    }
}
