package com.lukeneedham.wallet.ui

import com.lukeneedham.wallet.domain.ExtractedJourney
import com.lukeneedham.wallet.domain.Journey
import com.lukeneedham.wallet.domain.JourneyCalculator
import com.lukeneedham.wallet.domain.TicketDetailField
import com.lukeneedham.wallet.domain.TicketInput
import com.lukeneedham.wallet.domain.TicketPlace
import com.lukeneedham.wallet.domain.TicketType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/** What the add page and the edit page both do with [JourneyFields]. */
object JourneyFieldsLogic {

    /**
     * Works out again what depends on the boxes: the day of the arrival (until the user writes it), the time zones to read, whether the
     * arrival boxes are fine, and the length of the journey. [departureDate] and [departureTime] are the ticket's own boxes.
     */
    fun derive(fields: JourneyFields, departureDate: LocalDate?, departureTime: LocalTime?): JourneyFields {
        val arrivalTime = TicketInput.parseTime(fields.arrivalTimeText)
        var arrivalDate = TicketInput.parseDate(fields.arrivalDateText)
        var result = fields
        if (!fields.isArrivalDateEdited && arrivalTime != null && departureDate != null && departureTime != null) {
            val inferred = JourneyCalculator.arrivalDate(departureDate, departureTime, fields.originZone, arrivalTime, fields.destinationZone)
            result = result.copy(arrivalDateText = inferred.toString())
            arrivalDate = inferred
        }
        val canCompute = departureDate != null && departureTime != null && arrivalDate != null && arrivalTime != null
        return result.copy(
            isArrivalDateInvalid = result.arrivalDateText.isNotBlank() && arrivalDate == null,
            isArrivalTimeInvalid = result.arrivalTimeText.isNotBlank() && arrivalTime == null,
            originZoneLabel = if (departureDate != null && departureTime != null) {
                JourneyCalculator.zoneLabel(result.originZone, departureDate, departureTime)
            } else {
                null
            },
            destinationZoneLabel = if (arrivalDate != null && arrivalTime != null) {
                JourneyCalculator.zoneLabel(result.destinationZone, arrivalDate, arrivalTime)
            } else {
                null
            },
            calculatedDuration = if (canCompute) {
                JourneyCalculator.duration(departureDate!!, departureTime!!, result.originZone, arrivalDate!!, arrivalTime!!, result.destinationZone)
            } else {
                null
            },
        )
    }

    /**
     * The place whose time zone is looked up for [end]. A journey has its two places. Any other ticket has one zone, the one its date and
     * time are in: it is kept as the zone of the origin, and looked up from the venue and its address.
     */
    fun placeOf(type: TicketType, details: Map<TicketDetailField, String>, fields: JourneyFields, end: JourneyEnd): TicketPlace = when {
        type.hasJourney -> fields.place(end)
        else -> TicketPlace(
            name = details[TicketDetailField.Venue].orEmpty(),
            address = details[TicketDetailField.Address].orEmpty(),
            timeZone = fields.originZone,
        )
    }

    /** The ends whose zones the form of [type] has. */
    fun endsOf(type: TicketType): List<JourneyEnd> = if (type.hasJourney) JourneyEnd.entries else listOf(JourneyEnd.Origin)

    /** What is saved of a ticket that is not a journey: only the time zone of its date and time. */
    fun toZoneOnly(fields: JourneyFields): Journey = Journey(origin = TicketPlace(timeZone = fields.originZone))

    fun from(journey: Journey): JourneyFields = JourneyFields(
        originName = journey.origin.name,
        originAddress = journey.origin.address,
        originZone = journey.origin.timeZone,
        destinationName = journey.destination.name,
        destinationAddress = journey.destination.address,
        destinationZone = journey.destination.timeZone,
        arrivalDateText = journey.arrivalDate?.toString().orEmpty(),
        arrivalTimeText = journey.arrivalTime?.toString().orEmpty(),
        // A date that was saved is the user's: it stays as it is
        isArrivalDateEdited = journey.arrivalDate != null,
    )

    fun toJourney(fields: JourneyFields): Journey = Journey(
        origin = TicketPlace(fields.originName.trim(), fields.originAddress.trim(), fields.originZone),
        destination = TicketPlace(fields.destinationName.trim(), fields.destinationAddress.trim(), fields.destinationZone),
        arrivalDate = TicketInput.parseDate(fields.arrivalDateText),
        arrivalTime = TicketInput.parseTime(fields.arrivalTimeText),
    )

    /**
     * [fields] with what was found on the ticket put in. With [replace] it replaces what is in the boxes; without it only the empty
     * boxes are filled, so what the user typed stays. A place that is new has no time zone yet.
     */
    fun withFound(fields: JourneyFields, found: ExtractedJourney, replace: Boolean): JourneyFields {
        var result = fields
        found.origin?.let { place ->
            if (replace || (fields.originName.isBlank() && fields.originAddress.isBlank())) {
                result = result.copy(originName = place.name, originAddress = place.address, originZone = null)
            }
        }
        found.destination?.let { place ->
            if (replace || (fields.destinationName.isBlank() && fields.destinationAddress.isBlank())) {
                result = result.copy(destinationName = place.name, destinationAddress = place.address, destinationZone = null)
            }
        }
        found.arrivalTime?.let { time ->
            if (replace || fields.arrivalTimeText.isBlank()) {
                result = result.copy(
                    arrivalTimeText = time.toString(),
                    arrivalDateText = if (replace) "" else result.arrivalDateText,
                    isArrivalDateEdited = if (replace) false else result.isArrivalDateEdited,
                )
            }
        }
        return result
    }
}
