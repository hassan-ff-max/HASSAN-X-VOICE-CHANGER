
package com.hassanx.voicechanger

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object RecordingUtils {

    fun getRecordingName(file: File): String {
        return file.nameWithoutExtension
            .replace("_", " ")
    }

    fun getRecordingDate(file: File): String {
        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

        return formatter.format(
            Date(file.lastModified())
        )
    }

    fun getRecordingTime(file: File): String {
        val formatter = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        )

        return formatter.format(
            Date(file.lastModified())
        )
    }

    fun getFileExtension(file: File): String {
        return file.extension.uppercase(
            Locale.getDefault()
        )
    }

    fun getFormattedDuration(milliseconds: Long): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return String.format(
            Locale.getDefault(),
            "%02d:%02d",
            minutes,
            seconds
        )
    }

    fun isValidRecording(file: File): Boolean {
        return file.exists() &&
                file.isFile &&
                file.length() > 0L &&
                file.extension.equals(
                    "m4a",
                    ignoreCase = true
                )
    }
}
