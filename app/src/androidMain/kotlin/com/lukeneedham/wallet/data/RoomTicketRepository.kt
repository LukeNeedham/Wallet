package com.lukeneedham.wallet.data

import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.NewTicket
import com.lukeneedham.wallet.domain.Ticket
import com.lukeneedham.wallet.domain.TicketKind
import com.lukeneedham.wallet.domain.TicketType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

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
            date = ticket.date.toString(),
            time = ticket.time?.toString(),
        ),
    )

    /** A row that cannot be read is logged and left out, so that one bad row never hides the other tickets. */
    private fun toTicket(row: TicketEntity): Ticket? = try {
        Ticket(
            id = row.id,
            title = row.title,
            fileName = row.fileName,
            kind = TicketKind.valueOf(row.kind),
            type = TicketType.valueOf(row.type),
            details = TicketDetailsCodec.decode(row.details),
            date = LocalDate.parse(row.date),
            time = row.time?.let { LocalTime.parse(it) },
        )
    } catch (e: IllegalArgumentException) {
        Logger.e("Ticket ${row.id} cannot be read", e)
        null
    }
}
