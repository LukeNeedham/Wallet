package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One dot for each page of a pager, the one of [current] in the accent colour. Decorative: the page says where it is. */
@Composable
internal fun PagerDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val colors = AppTheme.current.colors
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (index == current) colors.accent.background else colors.border),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { PagerDots(count = 4, current = 1) }
}
