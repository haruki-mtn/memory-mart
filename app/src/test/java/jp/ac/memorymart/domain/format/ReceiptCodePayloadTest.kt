package jp.ac.memorymart.domain.format

import jp.ac.memorymart.domain.format.ReceiptCodePayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReceiptCodePayloadTest {
    @Test
    fun buildsAndParsesReceiptNumber() {
        val number = "MM-2026-U4829"
        val payload = ReceiptCodePayload.build(number)
        assertEquals("memorymart://receipt?v=1&no=MM-2026-U4829", payload)
        assertEquals(number, ReceiptCodePayload.parse(payload))
    }

    @Test
    fun rejectsInvalidPayloads() {
        val invalid = listOf(
            "",
            "https://receipt?v=1&no=MM-2026-U4829",
            "memorymart://post?v=1&no=MM-2026-U4829",
            "memorymart://receipt?v=2&no=MM-2026-U4829",
            "memorymart://receipt?v=1",
            "memorymart://receipt?v=1&no=",
            "memorymart://receipt?v=1&no= ",
            "memorymart://receipt?v=1&no=MM-2026-U4829&extra=1",
            "memorymart://receipt?v=1&no=MM-2026-U4829#fragment",
        )
        invalid.forEach { assertNull(ReceiptCodePayload.parse(it)) }
    }
}
