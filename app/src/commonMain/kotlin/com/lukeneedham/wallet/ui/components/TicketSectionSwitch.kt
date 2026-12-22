package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.ticket_section_codes
import com.lukeneedham.wallet.generated.resources.ticket_section_document
import com.lukeneedham.wallet.ui.TicketSection
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** Two buttons to choose what the card of a ticket shows: the ticket as it was shared, or only its [codeCount] QR codes and barcodes. */
@Composable
internal fun TicketSectionSwitch(
    section: TicketSection,
    codeCount: Int,
    onSelect: (TicketSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionButton(
            text = stringResource(Res.string.ticket_section_document),
            isSelected = section == TicketSection.Document,
            onClick = { onSelect(TicketSection.Document) },
        )
        SectionButton(
            text = stringResource(Res.string.ticket_section_codes, codeCount),
            isSelected = section == TicketSection.Codes,
            onClick = { onSelect(TicketSection.Codes) },
        )
    }
}

@Composable
private fun SectionButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val theme = AppTheme.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (isSelected) theme.colors.accent.background else theme.colors.card)
            .border(width = 1.dp, color = if (isSelected) theme.colors.accent.background else theme.colors.border, shape = shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = if (isSelected) theme.colors.accent.text else theme.colors.text.primary,
                fontFamily = theme.typefaces.body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { TicketSectionSwitch(section = TicketSection.Codes, codeCount = 2, onSelect = {}, modifier = Modifier.padding(16.dp)) }
}

@Preview
@Composable
private fun PreviewDocument() {
    AppTheme { TicketSectionSwitch(section = TicketSection.Document, codeCount = 2, onSelect = {}, modifier = Modifier.padding(16.dp)) }
}
