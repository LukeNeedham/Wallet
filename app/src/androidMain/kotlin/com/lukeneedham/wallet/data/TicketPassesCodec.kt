package com.lukeneedham.wallet.data

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.PageBox
import com.lukeneedham.wallet.domain.TicketCode
import com.lukeneedham.wallet.domain.TicketCodeKind
import com.lukeneedham.wallet.domain.TicketPass
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Turns the tickets of a file, with their codes, into the text kept in its row, and back. */
object TicketPassesCodec {

    fun encode(passes: List<TicketPass>): String {
        val array = JSONArray()
        passes.forEach { pass ->
            val codes = JSONArray()
            pass.codes.forEach { code ->
                codes.put(
                    JSONObject()
                        .put("content", code.content)
                        .put("kind", code.kind.name)
                        .put("page", code.pageIndex)
                        .put("left", code.box.left.toDouble())
                        .put("top", code.box.top.toDouble())
                        .put("right", code.box.right.toDouble())
                        .put("bottom", code.box.bottom.toDouble()),
                )
            }
            val json = JSONObject().put("codes", codes)
            pass.holder?.let { json.put("holder", it) }
            array.put(json)
        }
        return array.toString()
    }

    /** A text that cannot be read gives no tickets, and is logged. */
    fun decode(text: String): List<TicketPass> = try {
        val array = JSONArray(text)
        (0 until array.length()).map { index ->
            val json = array.getJSONObject(index)
            val codes = json.getJSONArray("codes")
            TicketPass(
                holder = if (json.has("holder")) json.getString("holder") else null,
                codes = (0 until codes.length()).map { codeIndex ->
                    val code = codes.getJSONObject(codeIndex)
                    TicketCode(
                        content = code.getString("content"),
                        kind = TicketCodeKind.valueOf(code.getString("kind")),
                        pageIndex = code.getInt("page"),
                        box = PageBox(
                            left = code.getDouble("left").toFloat(),
                            top = code.getDouble("top").toFloat(),
                            right = code.getDouble("right").toFloat(),
                            bottom = code.getDouble("bottom").toFloat(),
                        ),
                    )
                },
            )
        }
    } catch (e: JSONException) {
        Logger.e("Cannot read the tickets of a file", e)
        emptyList()
    } catch (e: IllegalArgumentException) {
        Logger.e("Cannot read the tickets of a file", e)
        emptyList()
    }
}
