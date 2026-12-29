package io.github.jan.einkaufszettel.root.data.local

import kotlin.js.Date
import kotlin.time.Instant

actual object DateTimerFormatter {
    actual fun format(date: Instant): String {
        return Date(date.toEpochMilliseconds().toDouble()).toDateString()
    }

}