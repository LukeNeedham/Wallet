package com.lukeneedham.wallet.ui.components

import androidx.compose.runtime.Composable
import com.lukeneedham.wallet.domain.TicketGroup
import com.lukeneedham.wallet.domain.TicketType
import com.lukeneedham.wallet.generated.resources.Res
import com.lukeneedham.wallet.generated.resources.group_attraction
import com.lukeneedham.wallet.generated.resources.group_other
import com.lukeneedham.wallet.generated.resources.group_show
import com.lukeneedham.wallet.generated.resources.group_travel
import com.lukeneedham.wallet.generated.resources.type_bus
import com.lukeneedham.wallet.generated.resources.type_cinema
import com.lukeneedham.wallet.generated.resources.type_concert
import com.lukeneedham.wallet.generated.resources.type_flight
import com.lukeneedham.wallet.generated.resources.type_museum
import com.lukeneedham.wallet.generated.resources.type_other
import com.lukeneedham.wallet.generated.resources.type_theatre
import com.lukeneedham.wallet.generated.resources.type_train
import org.jetbrains.compose.resources.stringResource

/** The name of [type] to read: `Train`. */
@Composable
internal fun ticketTypeText(type: TicketType): String = stringResource(
    when (type) {
        TicketType.Bus -> Res.string.type_bus
        TicketType.Train -> Res.string.type_train
        TicketType.Flight -> Res.string.type_flight
        TicketType.Concert -> Res.string.type_concert
        TicketType.Theatre -> Res.string.type_theatre
        TicketType.Cinema -> Res.string.type_cinema
        TicketType.Museum -> Res.string.type_museum
        TicketType.Other -> Res.string.type_other
    },
)

/** The name of [group] to read: `Travel`. */
@Composable
internal fun ticketGroupText(group: TicketGroup): String = stringResource(
    when (group) {
        TicketGroup.Travel -> Res.string.group_travel
        TicketGroup.Show -> Res.string.group_show
        TicketGroup.Attraction -> Res.string.group_attraction
        TicketGroup.Other -> Res.string.group_other
    },
)
