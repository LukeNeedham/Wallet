package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.lukeneedham.wallet.domain.TicketGroup
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A drop-down to pick the type of a ticket, with its [label] above it. The menu lists the types under the name of their group
 * (Travel, Show, Other). [hint] is shown below the box, to say where the selected type came from.
 */
@Composable
internal fun TicketTypeField(
    label: String,
    selected: TicketType,
    onSelect: (TicketType) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    var isOpen by remember { mutableStateOf(false) }
    var boxHeightPx by remember { mutableStateOf(0) }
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
        Box(modifier = Modifier.padding(top = 4.dp).fillMaxWidth().onSizeChanged { boxHeightPx = it.height }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(theme.colors.card)
                    .border(width = if (isOpen) 2.dp else 1.dp, color = if (isOpen) theme.colors.accent.background else theme.colors.border, shape = shape)
                    .clickable(role = Role.DropdownList) { isOpen = true }
                    .defaultMinSize(minHeight = 52.dp)
                    .padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(icon = ticketTypeIcon(selected), contentDescription = null, tint = theme.colors.text.primary)
                BasicText(
                    text = "${ticketGroupText(selected.group)} · ${ticketTypeText(selected)}",
                    modifier = Modifier.weight(1f).padding(start = 12.dp),
                    style = TextStyle(
                        color = theme.colors.text.primary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                    ),
                )
                AppIcon(icon = AppIcons.arrowDropDown, contentDescription = null, tint = theme.colors.text.secondary)
            }
            if (isOpen) {
                Popup(
                    alignment = Alignment.TopStart,
                    offset = IntOffset(0, boxHeightPx),
                    onDismissRequest = { isOpen = false },
                    properties = PopupProperties(focusable = true),
                ) {
                    TypeMenu(
                        selected = selected,
                        onSelect = {
                            isOpen = false
                            onSelect(it)
                        },
                    )
                }
            }
        }
        if (hint != null) {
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
    }
}

@Composable
private fun TypeMenu(selected: TicketType, onSelect: (TicketType) -> Unit) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(theme.colors.card)
            .heightIn(max = 360.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
    ) {
        TicketGroup.entries.forEach { group ->
            BasicText(
                text = ticketGroupText(group),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            TicketType.of(group).forEach { type ->
                val color = if (type == selected) theme.colors.accent.background else theme.colors.text.primary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onSelect(type) }
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIcon(icon = ticketTypeIcon(type), contentDescription = null, tint = color)
                    BasicText(
                        text = ticketTypeText(type),
                        modifier = Modifier.padding(start = 16.dp),
                        style = TextStyle(
                            color = color,
                            fontFamily = theme.typefaces.body,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = if (type == selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { TicketTypeField(label = "Type", selected = TicketType.Train, onSelect = {}, modifier = Modifier.padding(16.dp)) }
}

@Preview
@Composable
private fun PreviewMenu() {
    AppTheme { TypeMenu(selected = TicketType.Concert, onSelect = {}) }
}
