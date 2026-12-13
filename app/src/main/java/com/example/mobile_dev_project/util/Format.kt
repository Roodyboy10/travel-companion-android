package com.example.mobile_dev_project.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun formatLongDate(
    date: Long,
    locale: Locale,
    timeZoneOffset: Int,
): String
{
    // Source - https://stackoverflow.com/a/49684146
    // Posted by Basil Bourque, modified by community. See post 'Timeline' for change history
    // Retrieved 2026-11-26, License - CC BY-SA 4.0
    // Modified by me
    val dateTimeObj = Instant
        .ofEpochSecond(date)
        .atOffset(ZoneOffset.ofTotalSeconds(timeZoneOffset))
        .toZonedDateTime()

    return DateTimeFormatter
        .ofLocalizedDateTime(FormatStyle.LONG)
        .withLocale(locale)
        .format(dateTimeObj)
}