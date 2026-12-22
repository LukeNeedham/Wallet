package com.lukeneedham.wallet.ui.components

import androidx.compose.runtime.Composable
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.date_format
import com.lukeneedham.wallet.generated.resources.date_time_format
import com.lukeneedham.wallet.generated.resources.months_short
import com.lukeneedham.wallet.generated.resources.weekdays_short
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** When a ticket is, to read: `Tue 22 Dec 2026, 19:30`, or only the date when the ticket has no time. */
@Composable
internal fun ticketWhenText(date: LocalDate, time: LocalTime?): String {
    val dateText = ticketDateText(date)
    return if (time == null) dateText else stringResource(Res.string.date_time_format, dateText, time.toString())
}

/** The date of a ticket to read: `Tue 22 Dec 2026`. */
@Composable
internal fun ticketDateText(date: LocalDate): String {
    val weekdays = stringArrayResource(Res.array.weekdays_short)
    val months = stringArrayResource(Res.array.months_short)
    return stringResource(
        Res.string.date_format,
        weekdays[date.dayOfWeek.ordinal],
        date.day,
        months[date.month.ordinal],
        date.year,
    )
    return if (time == null) dateText else stringResource(Res.string.date_time_format, dateText, time.toString())
}
