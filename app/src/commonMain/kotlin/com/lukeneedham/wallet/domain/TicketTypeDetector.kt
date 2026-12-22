package com.lukeneedham.wallet.domain

/**
 * Guesses what a ticket is for from its text, by the words that belong to each type. The type with the most matches wins, and a text
 * that matches none gives null (the user then picks one). It is a guess that the user can override.
 */
object TicketTypeDetector {

    private val keywords: Map<TicketType, Regex> = mapOf(
        TicketType.Flight to words("flight", "boarding pass", "boarding", "airline", "airlines", "airways", "airport", "gate", "terminal", "e-ticket receipt"),
        TicketType.Train to words("train", "railway", "rail", "platform", "carriage", "eurostar", "lner", "avanti", "railcard", "seat reservation"),
        TicketType.Bus to words("bus", "coach", "flixbus", "megabus", "national express", "stagecoach", "busway"),
        TicketType.Cinema to words("cinema", "film", "movie", "odeon", "vue", "cineworld", "screen", "showcase", "imax", "picturehouse"),
        TicketType.Concert to words("concert", "gig", "tour", "festival", "arena", "live", "band", "orchestra", "symphony", "standing"),
        TicketType.Museum to words("museum", "museums", "gallery", "exhibition", "exhibit", "timed entry", "admission", "aquarium", "visitor attraction"),
        TicketType.Theatre to words("theatre", "theater", "musical", "stalls", "dress circle", "west end", "opera", "ballet", "comedy", "playhouse", "royal circle"),
    )

    fun detect(text: String): TicketType? {
        val scores = keywords.mapValues { (_, regex) -> regex.findAll(text).count() }
        val best = scores.maxByOrNull { it.value } ?: return null
        return if (best.value > 0) best.key else null
    }

    private fun words(vararg words: String): Regex =
        Regex("""\b(?:${words.joinToString("|") { Regex.escape(it) }})\b""", RegexOption.IGNORE_CASE)
}
