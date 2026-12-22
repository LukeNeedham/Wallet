package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
        TimePickerDialog(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initial: LocalTime?,
    onPicked: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = AppTheme.current
    val state = rememberTimePickerState(initialHour = initial?.hour ?: 12, initialMinute = initial?.minute ?: 0, is24Hour = true)
    // The clock is the Material one: it is given the colours of the app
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
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(theme.colors.card)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TimePicker(state = state, colors = colors)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                DialogAction(text = stringResource(Res.string.time_picker_cancel), onClick = onDismiss)
                DialogAction(text = stringResource(Res.string.time_picker_ok), onClick = { onPicked(state.hour, state.minute) })
            }
        }
    }
}

@Composable
private fun DialogAction(text: String, onClick: () -> Unit) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        style = TextStyle(
            color = theme.colors.accent.background,
            fontFamily = theme.typefaces.body,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { TimeField(label = "Time", value = "19:30", onValueChange = {}, modifier = Modifier.padding(16.dp)) }
}
