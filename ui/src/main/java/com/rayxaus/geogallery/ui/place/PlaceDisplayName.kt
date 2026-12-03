package com.rayxaus.geogallery.ui.place

import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale

internal fun getPlaceDisplayName(name: String?, createdAt: Instant, locale: Locale): String {
    if (name != null) return name

    val datePattern = DateFormat.getBestDateTimePattern(locale, "MMMd")
    val formatter = SimpleDateFormat(datePattern, locale)
    val dateText = formatter.format(Date.from(createdAt))

    return "New place · $dateText"
}
