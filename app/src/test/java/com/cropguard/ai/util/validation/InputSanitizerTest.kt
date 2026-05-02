package com.cropguard.ai.util.validation

import org.junit.Assert.assertEquals
import org.junit.Test

class InputSanitizerTest {

    private val sanitizer = InputSanitizer()

    @Test
    fun sanitizeText_stripsHtmlTags() {
        assertEquals("Hello world", sanitizer.sanitizeText("<script>alert(1)</script>Hello world"))
        assertEquals("Link", sanitizer.sanitizeText("<a href='x'>Link</a>"))
    }

    @Test
    fun sanitizeText_normalizesWhitespace() {
        assertEquals("a b c", sanitizer.sanitizeText("a   b   c"))
        assertEquals("trimmed", sanitizer.sanitizeText("  trimmed  "))
    }

    @Test
    fun sanitizeText_leavesPlainTextUnchanged() {
        assertEquals("plain", sanitizer.sanitizeText("plain"))
    }
}
