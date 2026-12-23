package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.calendar_action
import com.lukeneedham.wallet.generated.resources.calendar_missing
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * When the ticket is ([whenText], `Tue 22 Dec 2026, 19:30`), with an icon button at the right edge that adds the ticket to the calendar
 * through [onAddToCalendar]. [isCalendarMissing] shows that the phone has no calendar app to add it to.
 */
@Composable
internal fun TicketWhenRow(
    whenText: String,
    isCalendarMissing: Boolean,
    onAddToCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = whenText,
                modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            IconAction(
                icon = AppIcons.event,
                contentDescription = stringResource(Res.string.calendar_action),
                onClick = onAddToCalendar,
            )
        }
        if (isCalendarMissing) {
            BasicText(
                text = stringResource(Res.string.calendar_missing),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketWhenRow(whenText = "Tue 22 Dec 2026, 19:30", isCalendarMissing = false, onAddToCalendar = {})
    }
}

@Preview
@Composable
private fun PreviewCalendarMissing() {
    AppTheme {
        TicketWhenRow(whenText = "Tue 22 Dec 2026, 19:30", isCalendarMissing = true, onAddToCalendar = {})
    }
}
