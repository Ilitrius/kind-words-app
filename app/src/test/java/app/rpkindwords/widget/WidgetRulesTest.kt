package app.rpkindwords.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetRulesTest {
    private val fresh = WidgetData(category = "love", messageId = "de-love-001", text = "Hallo", lang = "de", epochDay = 100)

    @Test fun sameDayAndLanguageKeepsSentence() = assertFalse(WidgetRules.needsNewSentence(fresh, 100, "de"))
    @Test fun newDayRenews() = assertTrue(WidgetRules.needsNewSentence(fresh, 101, "de"))
    @Test fun languageChangeRenews() = assertTrue(WidgetRules.needsNewSentence(fresh, 100, "en"))
    @Test fun emptyRenews() = assertTrue(WidgetRules.needsNewSentence(WidgetData(), 100, "de"))
    @Test fun unknownCategoryMeansAll() { assertNull(WidgetRules.sanitizeCategory("bogus")); assertNull(WidgetRules.sanitizeCategory(null)) }
    @Test fun knownCategoryKept() = assertEquals("humor", WidgetRules.sanitizeCategory("humor"))

    @Test fun kikoScaleGrowsWithLevel() {
        assertEquals(0.75f, WidgetRules.kikoScale(0, 7), 0.0001f)
        assertEquals(1f, WidgetRules.kikoScale(7, 7), 0.0001f)
        assertTrue(WidgetRules.kikoScale(3, 7) > WidgetRules.kikoScale(2, 7))
    }

    @Test fun kikoScaleIsClamped() {
        assertEquals(0.75f, WidgetRules.kikoScale(-4, 7), 0.0001f)
        assertEquals(1f, WidgetRules.kikoScale(99, 7), 0.0001f)
        assertEquals(1f, WidgetRules.kikoScale(3, 0), 0.0001f)
    }

    @Test fun kikoPoseStaysInRange() {
        for (day in 19_000L..19_010L) for (hour in 0..23) {
            val i = WidgetRules.kikoPoseIndex(day, hour, 4)
            assertTrue(i in 0..3)
        }
        assertEquals(0, WidgetRules.kikoPoseIndex(19_000L, 5, 0))
    }

    @Test fun kikoPoseChangesOnlyEveryEightHours() {
        // Innerhalb eines 8-Stunden-Fensters bleibt die Pose gleich.
        assertEquals(WidgetRules.kikoPoseIndex(19_000L, 0, 4), WidgetRules.kikoPoseIndex(19_000L, 7, 4))
        assertEquals(WidgetRules.kikoPoseIndex(19_000L, 8, 4), WidgetRules.kikoPoseIndex(19_000L, 15, 4))
        // Pro Tag höchstens drei Wechsel.
        val changes = (1..23).count { WidgetRules.kikoPoseIndex(19_000L, it, 4) != WidgetRules.kikoPoseIndex(19_000L, it - 1, 4) }
        assertEquals(2, changes)
    }
}
