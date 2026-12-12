package com.ritmotu.app.ui

/** [heading] lets the screen bold the line and mark it as a heading for TalkBack. */
internal data class DocLine(val text: String, val heading: Boolean)

/** Bundled privacy policy (B1), copied from docs/legal at build time. */
internal const val PRIVACY_ASSET = "legal/privacy_policy.md"

/** Bundled open-source notices (B3), copied from THIRD_PARTY_NOTICES.md at build time. */
internal const val LICENSES_ASSET = "legal/third_party_notices.md"

private val HeadingPrefix = Regex("^#{1,6}\\s+")
private val TableDivider = Regex("^\\|[\\s:|-]+\\|$")
private val Emphasis = Regex("\\*\\*|`")

/**
 * Handles only the markdown our two legal docs use, which avoids adding a markdown library.
 * Bold and code marks are dropped and table rows are joined with " · ".
 */
internal fun parseDocument(markdown: String): List<DocLine> = markdown.lines().mapNotNull { raw ->
    val line = raw.trim()
    when {
        line.isEmpty() || TableDivider.matches(line) -> null

        HeadingPrefix.containsMatchIn(line) -> DocLine(plain(line.replace(HeadingPrefix, "")), heading = true)

        line.startsWith("|") -> DocLine(
            line.trim('|').split('|').joinToString(" · ") { plain(it.trim()) },
            heading = false
        )

        line.startsWith("> ") -> DocLine(plain(line.removePrefix("> ")), heading = false)

        line.startsWith("- ") -> DocLine("• " + plain(line.removePrefix("- ")), heading = false)

        else -> DocLine(plain(line), heading = false)
    }
}

private fun plain(text: String): String = text.replace(Emphasis, "")
