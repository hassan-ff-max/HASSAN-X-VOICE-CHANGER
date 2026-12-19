
package com.hassanx.voicechanger

import android.media.MediaMetadataRetriever
import java.io.File

data class AudioMetadata(
    val fileName: String,
    val durationMillis: Long,
    val fileSizeBytes: Long,
    val format: String
)

object AudioMetadataReader {

    fun read(file: File): AudioMetadata? {

        if (!file.exists() || !file.isFile || file.length() == 0L) {
            return null
        }

        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(file.absolutePath)

            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L

            AudioMetadata(
                fileName = file.nameWithoutExtension,
                durationMillis = duration,
                fileSizeBytes = file.length(),
                format = file.extension.uppercase()
            )

        } catch (_: Exception) {
            null

        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun getDurationText(file: File): String {
        val metadata = read(file) ?: return "00:00"

        return RecordingUtils.getFormattedDuration(
            metadata.durationMillis
        )
    }
}
