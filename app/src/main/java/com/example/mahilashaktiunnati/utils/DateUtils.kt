package com.example.mahilashaktiunnati.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    fun formatToDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun formatToDateTime(timestamp: Long): String {
        return dateTimeFormat.format(Date(timestamp))
    }
}
