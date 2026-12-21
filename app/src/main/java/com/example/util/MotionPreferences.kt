package com.example.util

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf

val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalHapticsEnabled = staticCompositionLocalOf { true }
val LocalIsEnglish = staticCompositionLocalOf { false }

fun isSystemAnimatorDisabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}
