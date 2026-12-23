package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A value that the app works out and the user cannot change, with its [label] above it and [explanation] below it. It is not a text box:
 * it has no border, no cursor and cannot be focused or tapped, and its tinted background tells it apart from the boxes that can be edited.
 */
@Composable
internal fun ComputedField(
    label: String,
    value: String,
    explanation: String,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = label,
            style = TextStyle(
                color = theme.colors.text.secondary,
                fontFamily = theme.typefaces.body,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
        )
        Column(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(theme.colors.accent.background.copy(alpha = 0.12f))
                .defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            BasicText(
                text = value,
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            BasicText(
                text = explanation,
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ComputedField(label = "Duration", value = "12h 10m", explanation = "Worked out from the departure and the arrival", modifier = Modifier.padding(16.dp))
    }
}
