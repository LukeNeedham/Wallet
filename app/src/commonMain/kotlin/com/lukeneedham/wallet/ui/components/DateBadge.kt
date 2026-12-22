package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.months_short
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The month and the day of [date] in a tinted block, to find a ticket by when it is at a glance. */
@Composable
internal fun DateBadge(date: LocalDate, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    val months = stringArrayResource(Res.array.months_short)
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.badge.background)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText(
            text = months[date.month.ordinal].uppercase(),
            style = TextStyle(
                color = theme.colors.badge.text,
                fontFamily = theme.typefaces.body,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        BasicText(
            text = date.day.toString(),
            style = TextStyle(
                color = theme.colors.badge.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { DateBadge(date = LocalDate(2026, 12, 29)) }
}
