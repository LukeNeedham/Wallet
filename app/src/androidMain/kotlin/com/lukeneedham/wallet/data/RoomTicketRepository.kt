package com.lukeneedham.wallet.data

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.Journey
import com.lukeneedham.wallet.domain.NewTicket
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketPlace
import com.lukeneedham.wallet.domain.TicketType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import java.util.UUID

/** [TicketRepository] kept in the Room database. */
class RoomTicketRepository(database: TicketDatabase) : TicketRepository {

    private val dao = database.ticketDao()

    override fun observeAll(): Flow<List<Ticket>> =
        dao.observeAll().map { rows -> rows.mapNotNull(::toTicket) }

    override suspend fun add(ticket: NewTicket): Long = dao.insert(
        TicketEntity(
            title = ticket.title,
            fileName = ticket.fileName,
            kind = ticket.kind.name,
            type = ticket.type.name,
            details = TicketDetailsCodec.encode(ticket.details),
            passes = TicketPassesCodec.encode(ticket.passes),
            uid = UUID.randomUUID().toString(),
            originName = ticket.journey.origin.name,
            originAddress = ticket.journey.origin.address,
            originZone = ticket.journey.origin.timeZone,
            destinationName = ticket.journey.destination.name,
            destinationAddress = ticket.journey.destination.address,
            destinationZone = ticket.journey.destination.timeZone,
            arrivalDate = ticket.journey.arrivalDate?.toString(),
            arrivalTime = ticket.journey.arrivalTime?.toString(),
            date = ticket.date.toString(),
            time = ticket.time?.toString(),
        ),
    )

    override suspend fun update(ticket: Ticket) = dao.update(
        TicketEntity(
            id = ticket.id,
            title = ticket.title,
            fileName = ticket.fileName,
            kind = ticket.kind.name,
            type = ticket.type.name,
            details = TicketDetailsCodec.encode(ticket.details),
            passes = TicketPassesCodec.encode(ticket.passes),
            uid = ticket.uid.ifBlank { null },
            originName = ticket.journey.origin.name,
            originAddress = ticket.journey.origin.address,
            originZone = ticket.journey.origin.timeZone,
            destinationName = ticket.journey.destination.name,
            destinationAddress = ticket.journey.destination.address,
            destinationZone = ticket.journey.destination.timeZone,
            arrivalDate = ticket.journey.arrivalDate?.toString(),
            arrivalTime = ticket.journey.arrivalTime?.toString(),
            date = ticket.date.toString(),
            time = ticket.time?.toString(),
        ),
    )

    override suspend fun delete(ticketId: Long) = dao.delete(ticketId)

    /**
     * The type of a row. A type that this build does not know was written by a build of another branch: the ticket is shown as an Other
     * ticket instead of being hidden, and the row keeps its type until the ticket is saved again.
     */
    private fun typeOf(row: TicketEntity): TicketType =
        TicketType.entries.firstOrNull { it.name == row.type }
            ?: TicketType.Other.also { Logger.w("Ticket ${row.id} has the unknown type ${row.type}: shown as ${it.name}") }

    /** A row that cannot be read is logged and left out, so that one bad row never hides the other tickets. */
    private fun toTicket(row: TicketEntity): Ticket? = try {
        Ticket(
            id = row.id,
            title = row.title,
            fileName = row.fileName,
            kind = TicketKind.valueOf(row.kind),
            type = typeOf(row),
            details = TicketDetailsCodec.decode(row.details),
            passes = TicketPassesCodec.decode(row.passes),
            uid = row.uid.orEmpty(),
            journey = Journey(
                origin = TicketPlace(row.originName.orEmpty(), row.originAddress.orEmpty(), row.originZone),
                destination = TicketPlace(row.destinationName.orEmpty(), row.destinationAddress.orEmpty(), row.destinationZone),
                arrivalDate = row.arrivalDate?.let { LocalDate.parse(it) },
                arrivalTime = row.arrivalTime?.let { LocalTime.parse(it) },
            ),
            date = LocalDate.parse(row.date),
            time = row.time?.let { LocalTime.parse(it) },
        )
    } catch (e: IllegalArgumentException) {
        Logger.e("Ticket ${row.id} cannot be read", e)
        null
    }
}
