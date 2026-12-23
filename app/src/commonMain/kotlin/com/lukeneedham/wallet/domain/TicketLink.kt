package com.lukeneedham.wallet.domain

/**
 * The link of a ticket, `https://www.lukeneedham.com/applink/wallet/ticket/<uid>`, which opens the ticket in the app (from a calendar event, say).
 * Every app of Luke's has its links under `https://www.lukeneedham.com/applink/<app>/`. Keep this in step with the `pathPrefix` of the intent
 * filter in the manifest, and with the entry of this app in `assetlinks.json` of the personal website.
 */
object TicketLink {

    private const val host = "www.lukeneedham.com"
    private const val prefix = "https://$host/applink/wallet/ticket/"
    private val uidPattern = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

    /** The link of the ticket with [uid]. */
    fun url(uid: String): String = prefix + uid

    /** The `uid` that [uri] names, or null when it is not a link of a ticket (another host or path, no UUID, anything after it). */
    fun parseUid(uri: String?): String? {
        if (uri == null || !uri.startsWith("https://")) return null
        val rest = uri.removePrefix("https://")
        if (!rest.substringBefore('/').equals(host, ignoreCase = true)) return null
        val segments = rest.substringAfter('/', "").substringBefore('?').substringBefore('#').split('/').filter { it.isNotEmpty() }
        if (segments.size != 4 || segments[0] != "applink" || segments[1] != "wallet" || segments[2] != "ticket") return null
        return segments[3].takeIf { uidPattern.matches(it) }?.lowercase()
    }

    /** Whether [uri] is an https link of this site: the activity sends these to the links, and everything else to the files that are shared. */
    fun isWebLink(uri: String?): Boolean = uri != null && uri.startsWith("https://")
}
