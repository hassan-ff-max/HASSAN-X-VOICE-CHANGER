
package com.hassanx.voicechanger

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var audioRecorder: AudioRecorder
    private lateinit var audioPlayer: AudioPlayer
    private lateinit var repository: RecordingRepository

    private lateinit var statusText: TextView
    private lateinit var recordingsText: TextView

    private lateinit var recordButton: Button
    private lateinit var playButton: Button
    private lateinit var shareButton: Button

    private var latestRecording: File? = null

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                startRecording()
            } else {
                statusText.text =
                    "Microphone permission required"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        audioRecorder = AudioRecorder(this)
        audioPlayer = AudioPlayer()
        repository = RecordingRepository(this)

        createMainScreen()
        refreshRecordings()
    }

    private fun createMainScreen() {

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 35, 28, 30)
            setBackgroundColor(Color.rgb(9, 9, 9))
        }

        val title = TextView(this).apply {
            text = "HASSAN X"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(212, 175, 55))
        }

        val subtitle = TextView(this).apply {
            text = "VOICE CHANGER"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        statusText = TextView(this).apply {
            text = "Your voice studio is ready"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(8, 30, 8, 30)
        }

        recordButton = createButton(
            "START RECORDING"
        ) {
            handleRecording()
        }

        playButton = createButton(
            "PLAY LATEST RECORDING"
        ) {
            playLatestRecording()
        }

        shareButton = createButton(
            "SHARE LATEST RECORDING"
        ) {
            shareLatestRecording()
        }

        val historyTitle = TextView(this).apply {
            text = "YOUR RECORDINGS"
            textSize = 19f
            setTextColor(Color.rgb(212, 175, 55))
            setPadding(0, 35, 0, 15)
        }

        recordingsText = TextView(this).apply {
            text = "No recordings yet"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(10, 10, 10, 20)
        }

        mainLayout.addView(title)
        mainLayout.addView(subtitle)
        mainLayout.addView(statusText)
        mainLayout.addView(recordButton)
        mainLayout.addView(playButton)
        mainLayout.addView(shareButton)
        mainLayout.addView(historyTitle)
        mainLayout.addView(recordingsText)

        val scrollView = ScrollView(this).apply {
            addView(mainLayout)
        }

        setContentView(scrollView)
    }

    private fun createButton(
        buttonText: String,
        action: () -> Unit
    ): Button {

        return Button(this).apply {
            text = buttonText
            textSize = 14f
            setTextColor(Color.BLACK)
            setBackgroundColor(
                Color.rgb(212, 175, 55)
            )

            setOnClickListener {
                action()
            }

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }
        }
    }

    private fun handleRecording() {

        if (audioRecorder.isRecording()) {
            stopRecording()
            return
        }

        val permissionGranted =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            startRecording()
        } else {
            permissionLauncher.launch(
                Manifest.permission.RECORD_AUDIO
            )
        }
    }

    private fun startRecording() {

        try {
            audioPlayer.stopAudio()

            audioRecorder.startRecording()

            recordButton.text = "STOP RECORDING"

            statusText.text = "Recording in progress..."

        } catch (exception: Exception) {

            statusText.text =
                exception.message ?: "Recording could not start"
        }
    }

    private fun stopRecording() {

        val savedFile = audioRecorder.stopRecording()

        recordButton.text = "START RECORDING"

        if (savedFile != null) {

            statusText.text = "Recording saved successfully!"

            refreshRecordings()

        } else {

            statusText.text = "Recording could not be saved"
        }
    }

    private fun playLatestRecording() {

        val file = latestRecording

        if (file == null || !file.exists()) {
            statusText.text = "No recording available"
            return
        }

        audioPlayer.playAudio(
            file,
            onComplete = {
                runOnUiThread {
                    statusText.text = "Playback completed"
                }
            },
            onError = { message ->
                runOnUiThread {
                    statusText.text = message
                }
            }
        )

        statusText.text = "Playing recording..."
    }

    private fun shareLatestRecording() {

        val file = latestRecording

        if (file == null) {
            statusText.text = "No recording available"
            return
        }

        val shared = RecordingSharer.shareRecording(
            this,
            file
        )

        statusText.text = if (shared) {
            "Opening share menu..."
        } else {
            "Unable to share recording"
        }
    }

    private fun refreshRecordings() {

        val recordings = repository.getAllRecordings()

        latestRecording = recordings.firstOrNull()

        playButton.isEnabled =
            latestRecording != null

        shareButton.isEnabled =
            latestRecording != null

        if (recordings.isEmpty()) {

            recordingsText.text = "No recordings yet"

            return
        }

        val displayText = recordings
            .take(10)
            .mapIndexed { index, file ->

                val duration =
                    AudioMetadataReader.getDurationText(file)

                "${index + 1}. ${RecordingUtils.getRecordingName(file)}\n" +
                "Date: ${RecordingUtils.getRecordingDate(file)}\n" +
                "Duration: $duration\n"
            }
            .joinToString("\n")

        recordingsText.text = displayText
    }

    override fun onDestroy() {

        audioPlayer.release()
        audioRecorder.release()

        super.onDestroy()
    }
}
