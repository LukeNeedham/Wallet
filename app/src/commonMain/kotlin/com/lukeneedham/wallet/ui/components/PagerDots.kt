package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * One dot for each page of a pager, the one of [current] in the accent colour: in a row, or in a column for a pager that is swiped up
 * and down ([isVertical]). Decorative: the page says where it is.
 */
@Composable
internal fun PagerDots(count: Int, current: Int, modifier: Modifier = Modifier, isVertical: Boolean = false) {
    val colors = AppTheme.current.colors
    val dots: @Composable () -> Unit = {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (index == current) colors.accent.background else colors.border),
            )
        }
    }
    if (isVertical) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) { dots() }
    } else {
        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) { dots() }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { PagerDots(count = 4, current = 1) }
}

@Preview
@Composable
private fun PreviewVertical() {
    AppTheme { PagerDots(count = 4, current = 1, isVertical = true) }
}
