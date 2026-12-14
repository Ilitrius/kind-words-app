package app.rpkindwords.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechTextTest {
    @Test fun emojiAndSymbolsAreDropped() {
        assertEquals("Ich liebe dich", SpeechText.clean("Ich liebe dich ❤️ 😊"))
    }

    @Test fun spacesBeforePunctuationAreRemovedAndWhitespaceCollapsed() {
        assertEquals("Hallo, Welt!", SpeechText.clean("Hallo  ,   Welt !"))
    }

    @Test fun apostropheAndEllipsisAreKept() {
        assertEquals("Don’t stop…", SpeechText.clean("Don’t stop…"))
        assertEquals("It's you, always.", SpeechText.clean("It's you, always."))
    }

    @Test fun umlautsAndDigitsAreKept() {
        assertEquals("Süß, 24 Stunden!", SpeechText.clean("Süß, 24 Stunden!"))
    }

    @Test fun onlyEmojiOrKaomojiIsNotSpeakable() {
        assertFalse(SpeechText.speakable("😊😊"))
        assertFalse(SpeechText.speakable("(◕‿◕)"))
        assertFalse(SpeechText.speakable("I"))
        assertFalse(SpeechText.speakable(""))
    }

    @Test fun sentencesWithWordsAreSpeakable() {
        assertTrue(SpeechText.speakable("Ich mag dich"))
        assertTrue(SpeechText.speakable("Hi 😊"))
    }

    @Test fun clipHashIsFirstEightHexOfSha1() {
        assertEquals("a9993e36", SpeechText.clipHash("abc"))
        assertEquals("da39a3ee", SpeechText.clipHash(""))
    }

    @Test fun clipHashChangesWithText() {
        assertTrue(SpeechText.clipHash("Ich liebe dich.") != SpeechText.clipHash("Ich liebe dich!"))
        assertEquals(8, SpeechText.clipHash("Äß😊").length)
    }
}
