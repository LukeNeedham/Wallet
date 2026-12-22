package com.lukeneedham.wallet.data

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** The date today, which is the only thing that moves a ticket from the upcoming ones to the previous ones. */
interface TodayProvider {
    /** Emits today's date at once, and again each time midnight passes. */
    val today: Flow<LocalDate>
}
