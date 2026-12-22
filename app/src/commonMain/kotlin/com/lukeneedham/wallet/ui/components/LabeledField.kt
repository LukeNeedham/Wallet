package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.ui.theme.AppTheme

/** A text box with its [label] above it, and [error] below it when there is something wrong with the [value]. */
@Composable
internal fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(8.dp)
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
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(theme.colors.card)
                .border(
                    width = 1.dp,
                    color = if (error == null) theme.colors.border else theme.colors.status.failed,
                    shape = shape,
                )
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                ),
                cursorBrush = SolidColor(theme.colors.text.primary),
                singleLine = true,
            )
        }
        if (error != null) {
            BasicText(
                text = error,
                modifier = Modifier.padding(top = 4.dp),
                style = TextStyle(
                    color = theme.colors.status.failed,
                    fontFamily = theme.typefaces.body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { LabeledField(label = "What is it?", value = "Hamilton", onValueChange = {}) }
}

@Preview
@Composable
private fun PreviewError() {
    AppTheme {
        LabeledField(label = "Date", value = "22 Dec", onValueChange = {}, error = "Write the date like 2026-12-22.")
    }
}
