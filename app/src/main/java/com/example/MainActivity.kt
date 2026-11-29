package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.example.model.ThemeMode
import com.example.ui.SayItScreen
import com.example.ui.SayItViewModel
import com.example.ui.theme.SayItTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SayItViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2.2: Hide content in recents/overview:
        // On Android 13+ (API 33+), use setRecentsScreenshotEnabled(false).
        // On older versions, use FLAG_SECURE without breaking edge-to-edge layout.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        } else {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }

        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        val focusInputOnStart = intent?.getBooleanExtra("EXTRA_FOCUS_INPUT", false) == true
        setContent {
            val state by viewModel.uiState.collectAsState()
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = when (state.themeMode) {
                ThemeMode.SYSTEM -> isSystemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SayItTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    SayItScreen(
                        viewModel = viewModel,
                        focusInputOnStart = focusInputOnStart
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // 2.1: Wipe residual audio recording onStop if active recording is not currently running
        if (viewModel.uiState.value.isReleasing) {
            viewModel.skipReleaseAnimation()
        } else if (!viewModel.recorderManager.isRecording.value) {
            viewModel.recorderManager.wipeData()
        }
    }
}
