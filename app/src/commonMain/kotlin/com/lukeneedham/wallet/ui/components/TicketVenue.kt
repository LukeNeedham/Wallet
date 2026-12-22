package com.lukeneedham.wallet.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.wallet.domain.MapLink
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.map_action
import com.lukeneedham.wallet.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** The place of a ticket that is at a venue (a museum): its [name] and [address], with a pin that opens it in Google Maps through [onOpenMap]. Nothing when both are empty. */
@Composable
internal fun TicketVenue(
    name: String,
    address: String,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (name.isBlank() && address.isBlank()) return
    val theme = AppTheme.current
    val mapUrl = MapLink.url(name, address)
    val mapDescription = stringResource(Res.string.map_action)
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
            BasicText(
                text = name.ifBlank { address },
                style = TextStyle(
                    color = theme.colors.text.primary,
                    fontFamily = theme.typefaces.body,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            if (name.isNotBlank() && address.isNotBlank()) {
                BasicText(
                    text = address,
                    style = TextStyle(
                        color = theme.colors.text.secondary,
                        fontFamily = theme.typefaces.body,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
        }
        if (mapUrl != null) {
            IconAction(icon = AppIcons.pin, contentDescription = mapDescription, onClick = { onOpenMap(mapUrl) })
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        TicketVenue(name = "Williamson Art Gallery", address = "Slatey Rd, Oxton, Birkenhead, Prenton CH43 4UE", onOpenMap = {})
    }
}
