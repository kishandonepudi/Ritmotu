package com.ritmotu.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DocLineTest {
    @Test
    fun `headings are flagged and stripped of hashes`() {
        assertEquals(
            listOf(DocLine("Privacy Policy", heading = true), DocLine("Short", heading = true)),
            parseDocument("# Privacy Policy\n## Short")
        )
    }

    @Test
    fun `bold, italic and code marks are dropped and bullets become dots`() {
        assertEquals(
            listOf(DocLine("• We collect no data. Uses x, planned", heading = false)),
            parseDocument("- **We collect no data.** Uses `x`, *planned*")
        )
    }

    @Test
    fun `table rows become plain cells and dividers and blanks are skipped`() {
        assertEquals(
            listOf(DocLine("Data · Sent", heading = false), DocLine("TV names · No", heading = false)),
            parseDocument("| Data | Sent |\n|---|:---:|\n\n| TV names | **No** |")
        )
    }

    @Test
    fun `quote marks are removed`() {
        assertEquals(listOf(DocLine("Policy version: 1.0", heading = false)), parseDocument("> Policy version: 1.0"))
    }
}
