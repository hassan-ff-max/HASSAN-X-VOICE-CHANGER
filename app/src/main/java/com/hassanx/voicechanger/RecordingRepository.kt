
package com.hassanx.voicechanger

import android.content.Context
import java.io.File

class RecordingRepository(context: Context) {

    private val recordingsFolder = File(
        context.filesDir,
        "recordings"
    )

    init {
        if (!recordingsFolder.exists()) {
            recordingsFolder.mkdirs()
        }
    }

    fun getAllRecordings(): List<File> {
        return recordingsFolder
            .listFiles()
            ?.filter {
                it.isFile &&
                it.extension.lowercase() == "m4a" &&
                it.length() > 0L
            }
            ?.sortedByDescending {
                it.lastModified()
            }
            ?: emptyList()
    }

    fun getRecordingCount(): Int {
        return getAllRecordings().size
    }

    fun findRecording(fileName: String): File? {
        if (fileName.isBlank()) return null

        return getAllRecordings().firstOrNull {
            it.name == fileName
        }
    }

    fun deleteRecording(file: File): Boolean {
        val canonicalFolder =
            recordingsFolder.canonicalFile

        val canonicalFile =
            file.canonicalFile

        if (canonicalFile.parentFile != canonicalFolder) {
            return false
        }

        return if (
            canonicalFile.exists() &&
            canonicalFile.isFile
        ) {
            canonicalFile.delete()
        } else {
            false
        }
    }

    fun getRecordingSize(file: File): Long {
        return if (
            file.exists() &&
            file.isFile
        ) {
            file.length()
        } else {
            0L
        }
    }

    fun getTotalStorageUsed(): Long {
        return getAllRecordings().sumOf {
            it.length()
        }
    }

    fun getFormattedSize(bytes: Long): String {
        val kb = bytes / 1024.0

        return if (kb >= 1024) {
            String.format(
                "%.2f MB",
                kb / 1024.0
            )
        } else {
            String.format(
                "%.2f KB",
                kb
            )
        }
    }
}
