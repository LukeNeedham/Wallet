package com.lukeneedham.wallet.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.lukeneedham.common.logger.Logger
import com.lukeneedham.wallet.domain.CalendarEvent

/** [CalendarEventLauncher] that sends the event to the calendar app with the insert-event intent, which needs no permission. */
class AndroidCalendarEventLauncher(private val context: Context) : CalendarEventLauncher {

    override fun add(event: CalendarEvent): Boolean {
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, event.title)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endMillis)
            .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, event.isAllDay)
            .putExtra(CalendarContract.Events.EVENT_TIMEZONE, event.timeZone)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, event.location)
            .putExtra(CalendarContract.Events.DESCRIPTION, event.description)
            // Started from the application context, which has no task of its own
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Logger.w("There is no calendar app to add ${event.title} to", e)
            false
        }
    }
}
