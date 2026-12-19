
# ==========================================
# HASSAN X VOICE CHANGER
# ProGuard / R8 Configuration
# ==========================================

# Keep AndroidX Activity classes
-keep class androidx.activity.** { *; }

# Keep AndroidX Core classes
-keep class androidx.core.** { *; }

# Keep app metadata classes
-keep class com.hassanx.voicechanger.AudioMetadata { *; }

# Preserve enum values used by voice effects
-keepclassmembers enum com.hassanx.voicechanger.VoiceEffect {
    *;
}

# Preserve source file and line information
-keepattributes SourceFile,LineNumberTable
