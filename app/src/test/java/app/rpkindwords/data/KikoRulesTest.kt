package app.rpkindwords.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KikoRulesTest {
    private val h = 3_600_000L

    @Test fun levelsFollowThresholds() {
        assertEquals(0, KikoRules.levelFor(0))
        assertEquals(0, KikoRules.levelFor(14))
        assertEquals(1, KikoRules.levelFor(15))
        assertEquals(KikoRules.maxLevel, KikoRules.levelFor(10_000))
    }

    @Test fun eventsGiveXpAndAreCappedPerDayAndType() {
        var s = KikoEntity()
        repeat(10) { s = KikoRules.apply(s, KikoEvent.SHARE, day = 100) }
        assertEquals(3 * KikoEvent.SHARE.xp, s.xp)
        s = KikoRules.apply(s, KikoEvent.FAVORITE, 100)
        assertEquals(3 * KikoEvent.SHARE.xp + KikoEvent.FAVORITE.xp, s.xp)
        repeat(3) { s = KikoRules.apply(s, KikoEvent.REMINDER, 100) }
        assertEquals(1, s.reminderToday)
    }

    @Test fun newDayResetsCounters() {
        var s = KikoEntity()
        repeat(3) { s = KikoRules.apply(s, KikoEvent.SHARE, 100) }
        val before = s.xp
        s = KikoRules.apply(s, KikoEvent.SHARE, 101)
        assertEquals(before + KikoEvent.SHARE.xp, s.xp)
        assertEquals(1, s.shareToday)
    }

    @Test fun levelUpAndMaxIsCapped() {
        var s = KikoEntity()
        var day = 0L
        repeat(200) { day++; repeat(3) { s = KikoRules.apply(s, KikoEvent.SHARE, day) } }
        assertEquals(KikoRules.maxLevel, s.level)
        assertEquals(KikoRules.thresholds.last(), s.xp)
        assertEquals(1f, KikoRules.progress(s.level, s.xp), 0f)
    }

    @Test fun progressIsWithinLevel() {
        assertEquals(0f, KikoRules.progress(0, 0), 0f)
        assertEquals(0.5f, KikoRules.progress(1, 27), 0.05f)
    }

    @Test fun restoreOnlyRaisesAndClamps() {
        val s = KikoEntity(xp = 100, level = KikoRules.levelFor(100), lastTickMillis = 5)
        assertEquals(100, KikoRules.restore(s, 20, 9).xp)
        val up = KikoRules.restore(s, 230, 9)
        assertEquals(230, up.xp)
        assertEquals(KikoRules.levelFor(230), up.level)
        assertEquals(KikoRules.thresholds.last(), KikoRules.restore(s, 99999, 9).xp)
        assertEquals(9L, KikoRules.restore(KikoEntity(), 10, 9).lastTickMillis)
    }

    @Test fun firstTickOnlySetsTimestamp() {
        val s = KikoRules.tick(KikoEntity(), 5 * h)
        assertEquals(0, s.xp)
        assertEquals(5 * h, s.lastTickMillis)
    }

    @Test fun offlineGrowthFromTimeDifferenceIsCapped() {
        val start = KikoEntity(lastTickMillis = 10 * h)
        assertEquals(1, KikoRules.tick(start, 16 * h).xp)
        assertEquals(KikoRules.PASSIVE_MAX_XP, KikoRules.tick(start, 10 * h + 1000 * h).xp)
    }

    @Test fun shortGapKeepsTimestampSoTimeIsNotLost() {
        val start = KikoEntity(lastTickMillis = 10 * h)
        val s = KikoRules.tick(start, 12 * h)
        assertEquals(0, s.xp)
        assertEquals(10 * h, s.lastTickMillis)
    }

    @Test fun clockRollbackGivesNoXp() {
        val s = KikoRules.tick(KikoEntity(xp = 3, lastTickMillis = 100 * h), 50 * h)
        assertEquals(3, s.xp)
        assertTrue(s.lastTickMillis == 50 * h)
    }

    private fun doDay(s: KikoEntity, day: Long) = KikoRules.apply(s, KikoEvent.REMINDER, day)

    @Test fun fiveDaysInARowGiveOneBonusAndRestartCycle() {
        var s = KikoEntity()
        for (d in 100L..103L) s = doDay(s, d)
        assertEquals(4, s.streakDays)
        assertEquals(4 * KikoEvent.REMINDER.xp, s.xp)
        s = doDay(s, 104)
        assertEquals(5 * KikoEvent.REMINDER.xp + KikoRules.STREAK_BONUS_XP, s.xp)
        assertEquals(0, s.streakDays)
        s = doDay(s, 105)
        assertEquals(1, s.streakDays)
    }

    @Test fun sameDayCountsOnlyOnce() {
        var s = KikoEntity()
        repeat(3) { s = KikoRules.apply(s, KikoEvent.SHARE, 100) }
        assertEquals(1, s.streakDays)
    }

    @Test fun oneMissedDayIsForgivenOncePerCycle() {
        var s = doDay(KikoEntity(), 100)
        s = doDay(s, 102) // Gnadentag
        assertEquals(2, s.streakDays)
        assertTrue(s.graceUsed)
        s = doDay(s, 104) // zweite Lücke im selben Zyklus: Neustart
        assertEquals(1, s.streakDays)
        assertEquals(false, s.graceUsed)
    }

    @Test fun longGapRestartsStreakWithoutBonus() {
        var s = KikoEntity()
        for (d in 100L..102L) s = doDay(s, d)
        s = doDay(s, 106)
        assertEquals(1, s.streakDays)
    }

    @Test fun clockRollbackDoesNotCountForStreak() {
        var s = doDay(KikoEntity(), 100)
        s = doDay(s, 99)
        assertEquals(1, s.streakDays)
        assertEquals(100L, s.lastStreakDay)
    }
}
