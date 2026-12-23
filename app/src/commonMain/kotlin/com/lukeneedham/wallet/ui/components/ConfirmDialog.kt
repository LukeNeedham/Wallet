package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** A dialog that asks the user to confirm something: a [title], a [message], and two text buttons. */
@Composable
internal fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = AppTheme.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = true)) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(theme.colors.card)
                .padding(24.dp),
        ) {
            BasicText(
                text = title,
                modifier = Modifier.padding(bottom = 12.dp),
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            BasicText(
                text = message,
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                DialogAction(text = cancelText, onClick = onDismiss)
                DialogAction(text = confirmText, onClick = onConfirm)
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ConfirmDialog(
            title = "Delete this ticket?",
            message = "The ticket and its file are removed from this phone. You can import the file again afterwards.",
            confirmText = "Delete",
            cancelText = "Cancel",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
