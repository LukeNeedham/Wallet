package com.lukeneedham.wallet.data

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.TicketDetailField
import org.json.JSONException
import org.json.JSONObject

/** Turns the details of a ticket into the text kept in its row (`{"Platform":"4"}`), and back. */
object TicketDetailsCodec {

    fun encode(details: Map<TicketDetailField, String>): String {
        val json = JSONObject()
        details.forEach { (field, value) -> json.put(field.name, value) }
        return json.toString()
    }

    /** A field that this version does not know, or a text that is not JSON, is left out and logged. */
    fun decode(text: String): Map<TicketDetailField, String> {
        val found = linkedMapOf<TicketDetailField, String>()
        try {
            val json = JSONObject(text)
            json.keys().forEach { key ->
                val field = TicketDetailField.entries.firstOrNull { it.name == key }
                if (field == null) Logger.w("Unknown ticket detail $key") else found[field] = json.getString(key)
            }
        } catch (e: JSONException) {
            Logger.e("Cannot read the ticket details", e)
        }
        return found
    }
}
