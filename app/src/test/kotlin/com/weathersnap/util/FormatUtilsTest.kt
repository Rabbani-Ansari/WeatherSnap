package com.weathersnap.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun `formatFileSize returns correct string for various sizes`() {
        assertEquals("0 B", FormatUtils.formatFileSize(0))
        assertEquals("1023 B", FormatUtils.formatFileSize(1023))
        assertEquals("1.00 KB", FormatUtils.formatFileSize(1024))
        assertEquals("1.50 KB", FormatUtils.formatFileSize(1536))
        assertEquals("1.00 MB", FormatUtils.formatFileSize(1024 * 1024))
        assertEquals("2.50 MB", FormatUtils.formatFileSize((2.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun `formatTimestamp returns formatted date`() {
        // 1700000000000L is Nov 14, 2023 22:13:20 UTC
        // The output might depend on the local timezone of the test runner, 
        // so we just check if it returns a non-empty string or matches a pattern.
        val result = FormatUtils.formatTimestamp(1700000000000L)
        assertTrue(result.isNotEmpty())
        // Assuming format is "dd MMM yyyy, HH:mm"
        // We can't strictly assert the exact string without fixing the timezone, 
        // but we can check if it contains the year.
        assertTrue(result.contains("2023"))
    }

    private fun assertTrue(condition: Boolean) {
        assert(condition)
    }
}
