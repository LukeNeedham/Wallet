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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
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
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * A drop-down to pick a time zone from [zones], with its [label] above it. [selected] is the zone that is in use (null when none was
 * found: [selectedText] then says so); [selectedText] is what the box shows for it, with its distance from UTC.
 */
@Composable
internal fun ZoneField(
    label: String,
    selected: String?,
    selectedText: String,
    zones: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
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
                BasicText(
                    text = selectedText,
                    modifier = Modifier.weight(1f),
                    style = TextStyle(
                        color = if (selected == null) theme.colors.text.secondary else theme.colors.text.primary,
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
                    ZoneMenu(
                        selected = selected,
                        zones = zones,
                        onSelect = {
                            isOpen = false
                            onSelect(it)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoneMenu(selected: String?, zones: List<String>, onSelect: (String) -> Unit) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    // The menu opens at the zone that is in use
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (zones.indexOf(selected) - 2).coerceAtLeast(0))
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .shadow(elevation = 8.dp, shape = shape)
            .clip(shape)
            .background(theme.colors.card)
            .heightIn(max = 360.dp),
    ) {
        items(zones) { zone ->
            val isSelected = zone == selected
            BasicText(
                text = zone,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onSelect(zone) }
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                style = TextStyle(
                    color = if (isSelected) theme.colors.accent.background else theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ZoneField(
            label = "Time zone",
            selected = "Europe/London",
            selectedText = "Europe/London (UTC+00:00)",
            zones = listOf("Europe/Amsterdam", "Europe/London", "Europe/Paris"),
            onSelect = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewMenu() {
    AppTheme { ZoneMenu(selected = "Europe/London", zones = listOf("Europe/Amsterdam", "Europe/London", "Europe/Paris"), onSelect = {}) }
}
