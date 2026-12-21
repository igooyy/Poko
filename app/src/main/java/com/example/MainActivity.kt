package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.AppLanguage
import com.example.domain.ThemeMode
import com.example.ui.navigation.PokoApp
import com.example.ui.theme.PokoTheme
import com.example.ui.viewmodel.PokoViewModel
import com.example.util.LocalHapticsEnabled
import com.example.util.LocalIsEnglish
import com.example.util.LocalReduceMotion
import com.example.util.isSystemAnimatorDisabled

class MainActivity : FragmentActivity() {

    private val viewModel: PokoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val systemReduced = remember { isSystemAnimatorDisabled(this) }
            val reduceMotion = prefs.reduceMotion || systemReduced

            CompositionLocalProvider(
                LocalReduceMotion provides reduceMotion,
                LocalHapticsEnabled provides prefs.hapticsEnabled,
                LocalIsEnglish provides (prefs.language == AppLanguage.EN),
            ) {
                PokoTheme(darkTheme = darkTheme) {
                    PokoApp(viewModel = viewModel)
                }
            }
        }
    }
}
