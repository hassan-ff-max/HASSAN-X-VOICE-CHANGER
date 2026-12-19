
package com.hassanx.voicechanger

import android.media.MediaPlayer
import java.io.File

class AudioPlayer {

    private var mediaPlayer: MediaPlayer? = null

    fun playAudio(
        audioFile: File,
        onComplete: (() -> Unit)? = null,
        onError: ((String) -> Unit)? = null
    ) {

        stopAudio()

        if (!audioFile.exists() || audioFile.length() == 0L) {
            onError?.invoke("Audio file not found")
            return
        }

        val player = MediaPlayer()

        try {
            player.setDataSource(audioFile.absolutePath)

            player.setOnPreparedListener {
                it.start()
            }

            player.setOnCompletionListener {
                stopAudio()
                onComplete?.invoke()
            }

            player.setOnErrorListener { _, _, _ ->
                stopAudio()
                onError?.invoke("Unable to play audio")
                true
            }

            mediaPlayer = player
            player.prepareAsync()

        } catch (exception: Exception) {
            try {
                player.release()
            } catch (_: Exception) {
            }

            mediaPlayer = null
            onError?.invoke(
                exception.message ?: "Audio playback failed"
            )
        }
    }

    fun pauseAudio() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun resumeAudio() {
        try {
            if (mediaPlayer != null &&
                mediaPlayer?.isPlaying == false
            ) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }

                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        }

        mediaPlayer = null
    }

    fun release() {
        stopAudio()
    }

    fun isPlaying(): Boolean {
        return try {
            mediaPlayer?.isPlaying == true
        } catch (_: Exception) {
            false
        }
    }
}
