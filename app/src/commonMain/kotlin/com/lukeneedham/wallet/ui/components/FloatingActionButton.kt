package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The main action of a page, floating over it: a 56dp rounded square in the accent colour. */
@Composable
internal fun FloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.current.colors
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(elevation = 6.dp, shape = shape)
            .clip(shape)
            .background(colors.accent.background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(icon = icon, contentDescription = contentDescription, tint = colors.accent.text)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { FloatingActionButton(icon = AppIcons.add, contentDescription = "Add a ticket", onClick = {}) }
}
