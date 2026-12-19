
package com.hassanx.voicechanger

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AudioRecorder(private val context: Context) {

    private var mediaRecorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var isRecording = false

    fun startRecording(): File {

        if (isRecording) {
            throw IllegalStateException("Recording is already running")
        }

        val recordingsFolder = File(
            context.filesDir,
            "recordings"
        )

        if (!recordingsFolder.exists()) {
            recordingsFolder.mkdirs()
        }

        val timestamp = SimpleDateFormat(
            "yyyyMMdd_HHmmss",
            Locale.getDefault()
        ).format(Date())

        val outputFile = File(
            recordingsFolder,
            "HassanVoice_$timestamp.m4a"
        )

        val recorder = if (Build.VERSION.SDK_INT >= 31) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            recorder.apply {
                setAudioSource(
                    MediaRecorder.AudioSource.MIC
                )

                setOutputFormat(
                    MediaRecorder.OutputFormat.MPEG_4
                )

                setAudioEncoder(
                    MediaRecorder.AudioEncoder.AAC
                )

                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)

                setOutputFile(outputFile.absolutePath)

                prepare()
                start()
            }

            mediaRecorder = recorder
            currentFile = outputFile
            isRecording = true

            return outputFile

        } catch (exception: Exception) {
            try {
                recorder.reset()
                recorder.release()
            } catch (_: Exception) {
            }

            outputFile.delete()
            throw exception
        }
    }

    fun stopRecording(): File? {

        if (!isRecording) {
            return null
        }

        val recorder = mediaRecorder
        val savedFile = currentFile

        isRecording = false
        mediaRecorder = null
        currentFile = null

        try {
            recorder?.stop()
        } catch (_: RuntimeException) {
            savedFile?.delete()
            return null
        } finally {
            try {
                recorder?.reset()
                recorder?.release()
            } catch (_: Exception) {
            }
        }

        return if (
            savedFile != null &&
            savedFile.exists() &&
            savedFile.length() > 0
        ) {
            savedFile
        } else {
            savedFile?.delete()
            null
        }
    }

    fun isRecording(): Boolean {
        return isRecording
    }

    fun release() {
        if (isRecording) {
            stopRecording()
        }

        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }

        mediaRecorder = null
        currentFile = null
        isRecording = false
    }
}
