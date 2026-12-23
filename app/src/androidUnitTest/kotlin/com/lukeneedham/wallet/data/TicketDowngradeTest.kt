package com.lukeneedham.wallet.data

import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals

class TicketDowngradeTest {

    @Test
    fun theTableOfTheDowngradeHasTheColumnsOfTheEntity() {
        val entityColumns = TicketEntity::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) && !it.isSynthetic }
            .map { it.name }
        // Room checks the table after a migration: a column that is missing here, or one too many, crashes the downgrade
        assertEquals(entityColumns.sorted(), TicketDowngrade.columnNames.sorted())
    }
}
