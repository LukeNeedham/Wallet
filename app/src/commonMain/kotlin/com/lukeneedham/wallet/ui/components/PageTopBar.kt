package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.back_action
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The title of a page, with the way back when [onBack] is given, and [actions] at the end. */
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
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) TextAction(text = stringResource(Res.string.back_action), onClick = onBack)
        BasicText(
            text = title,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            style = TextStyle(
                color = theme.colors.text.primary,
                fontFamily = theme.typefaces.body,
                fontSize = 22.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.SemiBold,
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
        PageTopBar(title = "Upcoming", onBack = {}, actions = { TextAction(text = "Settings", onClick = {}) })
    }
}
