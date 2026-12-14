package app.rpkindwords.data

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupReadLimitedTest {
    @Test fun smallInputIsReadCompletelyAsUtf8() {
        val text = "{\"ä\":\"ß😊\"}"
        assertEquals(text, BackupCodec.readLimited(ByteArrayInputStream(text.toByteArray(Charsets.UTF_8))))
    }

    @Test fun emptyInputGivesEmptyString() {
        assertEquals("", BackupCodec.readLimited(ByteArrayInputStream(ByteArray(0))))
    }

    @Test fun exactlyMaxBytesIsAccepted() {
        assertNotNull(BackupCodec.readLimited(ByteArrayInputStream(ByteArray(BackupCodec.MAX_BYTES) { 'a'.code.toByte() })))
    }

    @Test fun oneByteOverTheLimitIsRejected() {
        assertNull(BackupCodec.readLimited(ByteArrayInputStream(ByteArray(BackupCodec.MAX_BYTES + 1) { 'a'.code.toByte() })))
    }
}
