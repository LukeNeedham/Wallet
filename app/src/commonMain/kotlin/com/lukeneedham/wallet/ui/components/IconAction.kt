package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview


/** A button that is only an icon, as in a toolbar: 48dp by 48dp to touch, with [contentDescription] for TalkBack. */
@Composable
internal fun IconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(icon = icon, contentDescription = contentDescription, tint = AppTheme.current.colors.text.primary)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { IconAction(icon = AppIcons.history, contentDescription = "Previous tickets", onClick = {}) }
}
