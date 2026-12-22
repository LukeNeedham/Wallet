package com.lukeneedham.wallet.domain

/** The link that opens a place in Google Maps (in its app when it is installed). */
object MapLink {

    private const val searchUrl = "https://www.google.com/maps/search/?api=1&query="

    /** The link to [name] at [address], or null when both are empty. The name comes first so that a bus stop is found as itself. */
    fun url(name: String, address: String): String? {
        val query = listOf(name, address).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
        return if (query.isEmpty()) null else searchUrl + encode(query)
    }

    /** Percent-encodes [text] as UTF-8, keeping only the characters that a query may hold as they are. */
    internal fun encode(text: String): String = buildString {
        for (byte in text.encodeToByteArray()) {
            val code = byte.toInt() and 0xFF
            val char = code.toChar()
            if (code < 128 && (char.isLetterOrDigit() || char in "-_.~")) {
                append(char)
            } else {
                append('%')
                append(hexDigits[code shr 4])
                append(hexDigits[code and 0xF])
            }
        }
    }

    private const val hexDigits = "0123456789ABCDEF"
}
