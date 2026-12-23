package com.lukeneedham.wallet.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** A saved ticket. [fileName] is the copy of the original file in the app's own storage. [time] is null when the ticket has no time. */
data class Ticket(
    val id: Long,
    val title: String,
    val fileName: String,
    val kind: TicketKind,
    val type: TicketType,
    val date: LocalDate,
    val time: LocalTime?,
    /** The extra fields of the ticket's type that have a value. */
    val details: Map<TicketDetailField, String> = emptyMap(),
    /** Where it goes; empty for a type that has no journey. */
    val journey: Journey = Journey(),
    /** The tickets that the file holds, one per person (a PDF of two tickets has two); empty when none was found or for a ticket saved before they were read. */
    val passes: List<TicketPass> = emptyList(),
    /** A random id (a UUID) that is the same on every phone and never reused, unlike [id]: it is what the link of the ticket holds. Empty for a ticket not saved yet. */
    val uid: String = "",
) {
    /** Every QR code and barcode of the file once, each with the name of the person it is for. */
    val passCodes: List<PassCode> get() = PassCodes.distinct(passes)
}
