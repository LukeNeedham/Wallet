package com.lukeneedham.wallet.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** [TodayProvider] that reads the clock and the time zone of the device. */
@OptIn(ExperimentalTime::class)
class SystemTodayProvider : TodayProvider {

    override val today: Flow<LocalDate> = flow {
        while (true) {
            val timeZone = TimeZone.currentSystemDefault()
            val today = Clock.System.todayIn(timeZone)
            emit(today)
            val nextMidnight = today.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
            val untilMidnight = nextMidnight - Clock.System.now()
            // A second after midnight, so that the clock is surely on the new day
            delay(untilMidnight.inWholeMilliseconds.coerceAtLeast(0L) + oneSecondMillis)
        }
    }

    private companion object {
        const val oneSecondMillis = 1_000L
    }
}
