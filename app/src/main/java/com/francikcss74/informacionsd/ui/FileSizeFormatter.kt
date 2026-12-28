package com.francikcss74.informacionsd.ui

import java.util.Locale

object FileSizeFormatter {
    private val units = listOf("B", "KB", "MB", "GB", "TB")

    fun format(bytes: Long): String {
        if (bytes <= 0L) {
            return "0 B"
        }

        var value = bytes.toDouble()
        var unitIndex = 0
        while (value >= 1024.0 && unitIndex < units.lastIndex) {
            value /= 1024.0
            unitIndex += 1
        }

        return if (unitIndex == 0) {
            "$bytes B"
        } else {
            String.format(Locale.getDefault(), "%.1f %s", value, units[unitIndex])
        }
    }

    fun formatDuration(days: Double): String {
        return when {
            days < 1.0 -> "menos de 1 día"
            days < 2.0 -> "1 día"
            days < 30.0 -> String.format(Locale.getDefault(), "%.0f días", days)
            days < 365.0 -> String.format(Locale.getDefault(), "%.1f meses", days / 30.0)
            else -> String.format(Locale.getDefault(), "%.1f años", days / 365.0)
        }
    }
}
