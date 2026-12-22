package com.lukeneedham.wallet.domain

/**
 * Finds the names of the people a ticket is for in the lines of a page. Two ways of writing one are known: a name followed by
 * the booking reference (`Luke Needham - 26-7R-CZRL`), and a name after a label (`Ticket holder: Luke Needham`).
 */
object HolderNameFinder {

    private val nameWord = """\p{Lu}[\p{L}'’.\-]*"""
    private val nameWords = """$nameWord(?:\s+\p{L}[\p{L}'’.\-]*){1,3}"""

    /** `Luke Needham - 26-7R-CZRL`: the reference has a digit and a letter and no currency sign, which `Free Admission - £0.00` does not. */
    private val withReference = Regex("""^($nameWords)\s+[-–—]\s+(?=[\w-]*\d)(?=[\w-]*\p{L})[\w-]{4,}$""")

    private val labelled = Regex(
        """^(?:ticket holder|holder|name|guest|visitor|passenger|attendee|lead booker)\s*:\s*($nameWord(?:\s+\p{L}[\p{L}'’.\-]*){0,3})$""",
        RegexOption.IGNORE_CASE,
    )

    fun find(lines: List<ScannedLine>): List<HolderName> = lines.mapNotNull { line ->
        val text = line.text.trim()
        val name = (withReference.find(text) ?: labelled.find(text))?.groupValues?.get(1)?.trim()
        name?.let { HolderName(it, line.box) }
    }
}
