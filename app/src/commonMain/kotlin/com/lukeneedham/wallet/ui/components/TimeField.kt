package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.domain.TicketInput
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.time_picker_action
import com.lukeneedham.wallet.generated.resources.time_picker_cancel
import com.lukeneedham.wallet.generated.resources.time_picker_ok
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A box for a time of day: the user types the digits on a number keyboard (`1930` becomes `19:30`), or picks the time on the clock
 * of the Material time picker, which a button at the end of the box opens.
 */
@Composable
internal fun TimeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    var isPickerOpen by remember { mutableStateOf(false) }
    val pickerDescription = stringResource(Res.string.time_picker_action)
    LabeledField(
        label = label,
        value = value,
        onValueChange = { onValueChange(formatTimeDigits(it)) },
        modifier = modifier,
        error = error,
        keyboardType = KeyboardType.Number,
        trailing = {
            IconAction(icon = AppIcons.schedule, contentDescription = pickerDescription, onClick = { isPickerOpen = true })
        },
    )
    if (isPickerOpen) {
        ClockDialog(
            title = label,
            initial = TicketInput.parseTime(value),
            onPicked = { hour, minute ->
                isPickerOpen = false
                onValueChange("${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}")
            },
            onDismiss = { isPickerOpen = false },
        )
    }
}

/** Keeps the digits that the user typed (at most four) and puts the colon after the hours: `1930` is `19:30`. */
internal fun formatTimeDigits(text: String): String {
    val digits = text.filter { it.isDigit() }.take(4)
    return if (digits.length > 2) "${digits.take(2)}:${digits.drop(2)}" else digits
}

/**
 * The time picker of Material in its dialog, titled with the name of the field being edited. The dialog, the clock and the buttons are
 * Material's own, given the colours of the app (dark or light) and nothing else.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClockDialog(
    title: String,
    initial: LocalTime?,
    onPicked: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = AppTheme.current
    val state = rememberTimePickerState(initialHour = initial?.hour ?: 12, initialMinute = initial?.minute ?: 0, is24Hour = true)
    val colors = TimePickerDefaults.colors(
        containerColor = theme.colors.card,
        clockDialColor = theme.colors.background,
        selectorColor = theme.colors.accent.background,
        clockDialSelectedContentColor = theme.colors.accent.text,
        clockDialUnselectedContentColor = theme.colors.text.primary,
        periodSelectorBorderColor = theme.colors.border,
        periodSelectorSelectedContainerColor = theme.colors.accent.background,
        periodSelectorUnselectedContainerColor = theme.colors.card,
        periodSelectorSelectedContentColor = theme.colors.accent.text,
        periodSelectorUnselectedContentColor = theme.colors.text.primary,
        timeSelectorSelectedContainerColor = theme.colors.accent.background,
        timeSelectorUnselectedContainerColor = theme.colors.background,
        timeSelectorSelectedContentColor = theme.colors.accent.text,
        timeSelectorUnselectedContentColor = theme.colors.text.primary,
    )
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = theme.colors.accent.background)
    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = theme.colors.text.primary) },
        confirmButton = {
            TextButton(onClick = { onPicked(state.hour, state.minute) }, colors = buttonColors) {
                Text(stringResource(Res.string.time_picker_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = buttonColors) { Text(stringResource(Res.string.time_picker_cancel)) }
        },
        containerColor = theme.colors.card,
    ) {
        // The icon that switches between the clock and the keyboard takes the colour of the content
        CompositionLocalProvider(LocalContentColor provides theme.colors.text.primary) {
            TimePicker(state = state, colors = colors)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { TimeField(label = "Time", value = "19:30", onValueChange = {}, modifier = Modifier.padding(16.dp)) }
}
