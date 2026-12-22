package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.ui.theme.AppTheme

/**
 * A text box with its [label] above it, and [error] below it when there is something wrong with the [value]. A [readOnly] box shows
 * a value that the user cannot change; [keyboardType] is the keyboard that comes up. With [selectAllOnFocus] the whole [value] is selected
 * when the box gets the focus, so that what the user types replaces it.
 */
@Composable
internal fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    readOnly: Boolean = false,
    focusRequester: FocusRequester? = null,
    selectAllOnFocus: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailing: (@Composable () -> Unit)? = null,
) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    var isFocused by remember { mutableStateOf(false) }
    var textFieldValue by remember { mutableStateOf(TextFieldValue(value)) }
    if (textFieldValue.text != value) textFieldValue = TextFieldValue(value)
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
                    width = if (isFocused || error != null) 2.dp else 1.dp,
                    color = when {
                        error != null -> theme.colors.status.failed
                        isFocused -> theme.colors.accent.background
                        else -> theme.colors.border
                    },
                    shape = shape,
                )
                .defaultMinSize(minHeight = 52.dp)
                .padding(start = 16.dp, end = if (trailing == null) 16.dp else 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val fieldModifier = Modifier
                    .weight(1f)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .onFocusChanged {
                        isFocused = it.isFocused
                        if (it.isFocused && selectAllOnFocus) {
                            textFieldValue = textFieldValue.copy(selection = TextRange(0, textFieldValue.text.length))
                        }
                    }
                val textStyle = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                )
                if (selectAllOnFocus) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = {
                            textFieldValue = it
                            if (it.text != value) onValueChange(it.text)
                        },
                        modifier = fieldModifier,
                        textStyle = textStyle,
                        cursorBrush = SolidColor(theme.colors.text.primary),
                        singleLine = true,
                        readOnly = readOnly,
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    )
                } else {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = fieldModifier,
                        textStyle = textStyle,
                        cursorBrush = SolidColor(theme.colors.text.primary),
                        singleLine = true,
                        readOnly = readOnly,
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    )
                }
                trailing?.invoke()
            }
        }
        if (hint != null && error == null) {
            BasicText(
                text = hint,
                modifier = Modifier.padding(top = 4.dp),
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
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
