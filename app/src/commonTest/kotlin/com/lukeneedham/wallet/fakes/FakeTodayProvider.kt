package com.lukeneedham.wallet.fakes

import com.lukeneedham.wallet.data.TodayProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

class FakeTodayProvider(date: LocalDate) : TodayProvider {
    override val today: Flow<LocalDate> = flowOf(date)
}
