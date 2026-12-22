package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.back_action
import com.lukeneedham.wallet.generated.resources.history_action
import com.lukeneedham.wallet.generated.resources.settings_action
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A top app bar: the way back as an arrow when [onBack] is given, the [title], and [actions] at the end, which are icon buttons
 * ([IconAction]) and never words.
 */
@Composable
internal fun PageTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val theme = AppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconAction(icon = AppIcons.arrowBack, contentDescription = stringResource(Res.string.back_action), onClick = onBack)
        }
        BasicText(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = if (onBack == null) 16.dp else 8.dp),
            style = TextStyle(
                color = theme.colors.text.primary,
                fontFamily = theme.typefaces.body,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        actions()
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        PageTopBar(
            title = "Upcoming",
            actions = {
                IconAction(icon = AppIcons.history, contentDescription = stringResource(Res.string.history_action), onClick = {})
                IconAction(icon = AppIcons.settings, contentDescription = stringResource(Res.string.settings_action), onClick = {})
            },
        )
    }
}

@Preview
@Composable
private fun PreviewBack() {
    AppTheme { PageTopBar(title = "Hamilton", onBack = {}) }
}
