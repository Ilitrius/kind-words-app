package app.rpkindwords.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Prüft die mitgelieferten Inhalte (Sätze und Aufnahmen) auf Konsistenz zwischen den Sprachen und mit den Dateien. */
class ContentIntegrityTest {
    private fun load(lang: String): ContentFile {
        val f = File("src/main/assets/messages/messages_$lang.json")
        assumeTrue(f.exists())
        return ContentParser.parse(f.readText())!!
    }

    @Test fun bothLanguagesHaveTheSameSentenceIds() {
        val de = load("de").items.map { it.id.removePrefix("de-") }.toSet()
        val en = load("en").items.map { it.id.removePrefix("en-") }.toSet()
        assertEquals("Nur in de: ${de - en}, nur in en: ${en - de}", de, en)
    }

    @Test fun categoryMatchesBetweenLanguages() {
        val de = load("de").items.associate { it.id.removePrefix("de-") to it.category }
        val en = load("en").items.associate { it.id.removePrefix("en-") to it.category }
        val diff = de.filter { (id, c) -> en[id] != null && en[id] != c }.keys
        assertTrue("Kategorie weicht ab: $diff", diff.isEmpty())
    }

    @Test fun noDuplicateTextsAndNoOuterWhitespaceOrOverlongText() {
        for (lang in Languages.supported) {
            val items = load(lang).items
            val dupes = items.groupBy { it.text }.filter { it.value.size > 1 }.values.map { v -> v.map { it.id } }
            assertTrue("Doppelte Sätze in $lang: $dupes", dupes.isEmpty())
            assertTrue("Satz zu lang in $lang", items.all { it.text.length <= 200 })
            assertTrue("Leerraum am Rand in $lang", items.all { it.text == it.text.trim() })
        }
    }

    @Test fun everyVoiceClipBelongsToACurrentSentence() {
        for (lang in Languages.supported) {
            val dir = File("src/main/assets/voice/$lang")
            assumeTrue(dir.isDirectory)
            val byId = load(lang).items.associateBy { it.id }
            val bad = dir.listFiles().orEmpty().map { it.nameWithoutExtension }.filter { stem ->
                val id = stem.substringBeforeLast('-')
                val hash = stem.substringAfterLast('-')
                byId[id]?.let { app.rpkindwords.speech.SpeechText.clipHash(it.text) } != hash
            }
            assertTrue("Veraltete oder verwaiste Aufnahmen in $lang: ${bad.take(10)}", bad.isEmpty())
        }
    }
}
