
package com.hassanx.voicechanger

import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaCodec
import java.io.File

enum class VoiceEffect {
    NORMAL,
    DEEP,
    HIGH,
    ROBOT
}

class VoiceEffectProcessor {

    fun getEffectName(effect: VoiceEffect): String {
        return when (effect) {
            VoiceEffect.NORMAL -> "Normal"
            VoiceEffect.DEEP -> "Deep Voice"
            VoiceEffect.HIGH -> "High Voice"
            VoiceEffect.ROBOT -> "Robot Voice"
        }
    }

    fun getAvailableEffects(): List<VoiceEffect> {
        return listOf(
            VoiceEffect.NORMAL,
            VoiceEffect.DEEP,
            VoiceEffect.HIGH,
            VoiceEffect.ROBOT
        )
    }

    fun getEffectDescription(effect: VoiceEffect): String {
        return when (effect) {
            VoiceEffect.NORMAL ->
                "Original voice without changes"

            VoiceEffect.DEEP ->
                "Lower-pitched voice effect"

            VoiceEffect.HIGH ->
                "Higher-pitched voice effect"

            VoiceEffect.ROBOT ->
                "Electronic robotic voice effect"
        }
    }

    fun isSupportedAudio(file: File): Boolean {
        return file.exists() &&
                file.isFile &&
                file.length() > 0L &&
                file.extension.lowercase() in
                listOf("m4a", "mp3", "wav", "aac")
    }
}
