
package com.hassanx.voicechanger

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object RecordingSharer {

    fun shareRecording(
        context: Context,
        audioFile: File
    ): Boolean {

        if (
            !audioFile.exists() ||
            !audioFile.isFile ||
            audioFile.length() == 0L
        ) {
            return false
        }

        return try {

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                audioFile
            )

            val shareIntent = Intent(
                Intent.ACTION_SEND
            ).apply {
                type = "audio/mp4"

                putExtra(
                    Intent.EXTRA_STREAM,
                    contentUri
                )

                putExtra(
                    Intent.EXTRA_TITLE,
                    audioFile.name
                )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }

            val chooser = Intent.createChooser(
                shareIntent,
                "Share HASSAN X Voice Recording"
            )

            context.startActivity(chooser)

            true

        } catch (_: Exception) {
            false
        }
    }
}
