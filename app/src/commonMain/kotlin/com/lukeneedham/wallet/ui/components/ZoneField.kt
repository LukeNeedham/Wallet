package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.journey_zone_close
import com.lukeneedham.wallet.ui.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** A time zone to pick: its id (`Europe/London`) and what is shown for it, with its distance from UTC (`Europe/London (UTC+00:00)`). */
internal class ZoneOption(val id: String, val label: String)

/**
 * A time zone to pick from [options], with its [label] above it. It is a box that shows the zone in use ([selectedText]; [selected] is
 * null when none was found). Tapping it turns it into a text box with the keyboard, and the list of the zones that match what is typed
 * (the id or the offset: `london`, `+01:00`) opens right under it; the page scrolls to show both.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ZoneField(
    label: String,
    selected: String?,
    selectedText: String,
    options: List<ZoneOption>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    var isOpen by remember { mutableStateOf(false) }
    // What the user typed to search; null until they type, and the box then shows the zone in use and the list holds all the zones
    var typed by remember { mutableStateOf<String?>(null) }
    val closeDescription = stringResource(Res.string.journey_zone_close)
    val focusRequester = remember { FocusRequester() }
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(isOpen) {
        if (isOpen) {
            focusRequester.requestFocus()
            // The keyboard takes room: wait for it, then scroll the page to the box and the list under it
            delay(300)
            bringIntoView.bringIntoView()
        }
    }
    Column(modifier = modifier.fillMaxWidth().bringIntoViewRequester(bringIntoView)) {
        if (isOpen) {
            LabeledField(
                label = label,
                value = typed ?: selectedText,
                onValueChange = { typed = it },
                focusRequester = focusRequester,
                selectAllOnFocus = true,
                trailing = {
                    IconAction(
                        icon = AppIcons.arrowDropDown,
                        contentDescription = closeDescription,
                        onClick = {
                            isOpen = false
                            typed = null
                        },
                    )
                },
            )
            ZoneList(
                selected = selected,
                options = typed?.let { matching(options, it) } ?: options,
                // The list opens with the zone in use at the top, until the user types
                scrollToSelected = typed == null,
                onSelect = {
                    isOpen = false
                    typed = null
                    onSelect(it)
                },
            )
        } else {
            BasicText(
                text = label,
                style = TextStyle(
                    color = theme.colors.text.secondary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
            )
            Row(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .background(theme.colors.card)
                    .border(width = 1.dp, color = theme.colors.border, shape = shape)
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
        }
    }
}

/** The zones whose id or label contain every word of [query] (`new york`, `+01`), in any case; all of them for an empty [query]. */
private fun matching(options: List<ZoneOption>, query: String): List<ZoneOption> {
    val words = query.lowercase().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return options
    return options.filter { option ->
        val text = option.label.lowercase().replace('_', ' ')
        words.all { it in text }
    }
}

@Composable
private fun ZoneList(selected: String?, options: List<ZoneOption>, scrollToSelected: Boolean, onSelect: (String) -> Unit) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(16.dp)
    val firstIndex = if (scrollToSelected) options.indexOfFirst { it.id == selected }.coerceAtLeast(0) else 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = firstIndex)
    LaunchedEffect(options, firstIndex) { listState.scrollToItem(firstIndex) }
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(theme.colors.card)
            .border(width = 1.dp, color = theme.colors.border, shape = shape)
            .heightIn(max = 240.dp),
    ) {
        LazyColumn(state = listState) {
            items(options, key = { it.id }) { option ->
                val isSelected = option.id == selected
                BasicText(
                    text = option.label,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isSelected) theme.colors.accent.background.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable(role = Role.Button) { onSelect(option.id) }
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
}

private fun previewOptions() = listOf(
    ZoneOption("Europe/Amsterdam", "Europe/Amsterdam (UTC+01:00)"),
    ZoneOption("Europe/London", "Europe/London (UTC+00:00)"),
    ZoneOption("Europe/Paris", "Europe/Paris (UTC+01:00)"),
)

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ZoneField(
            label = "Time zone",
            selected = "Europe/London",
            selectedText = "Europe/London (UTC+00:00)",
            options = previewOptions(),
            onSelect = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewList() {
    AppTheme { ZoneList(selected = "Europe/London", options = previewOptions(), scrollToSelected = true, onSelect = {}) }
}
