package com.example.uno.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val shortFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("es", "MX"))
    private val dayFormatter = SimpleDateFormat("dd MMM", Locale("es", "MX"))

    fun fullDate(timestamp: Long): String = shortFormatter.format(Date(timestamp))

    fun shortDate(timestamp: Long): String = dayFormatter.format(Date(timestamp))
}
