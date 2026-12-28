package com.musiccontrol.embedding

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.musiccontrol.embedding.media.MediaControlManager
import com.musiccontrol.embedding.ui.ControlScreen
import com.musiccontrol.embedding.ui.SetupScreen
import com.musiccontrol.embedding.ui.theme.MusicControlEmbeddingTheme

class MainActivity : ComponentActivity() {

    private lateinit var mediaControlManager: MediaControlManager
    private val isEmbeddingModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mediaControlManager = MediaControlManager(this)

        setContent {
            MusicControlEmbeddingTheme {
                val hasPermission by mediaControlManager.hasPermission.collectAsState()
                val isPlaying by mediaControlManager.isPlaying.collectAsState()
                val isEmbeddingMode by isEmbeddingModeState

                if (isEmbeddingMode) {
                    ControlScreen(
                        isPlaying = isPlaying,
                        onNext = { mediaControlManager.skipToNext() },
                        onPlayPause = { mediaControlManager.playPause() },
                        onPrevious = { mediaControlManager.skipToPrevious() },
                        onExitEmbedding = { exitEmbeddingMode() }
                    )
                } else {
                    SetupScreen(
                        hasNotificationAccess = hasPermission,
                        onRequestPermission = { openNotificationListenerSettings() },
                        onStartApp = { enterEmbeddingMode() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val granted = mediaControlManager.refreshPermissionState()
        if (isEmbeddingModeState.value && granted) {
            mediaControlManager.startObserving()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaControlManager.stopObserving()
    }

    private fun openNotificationListenerSettings() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun enterEmbeddingMode() {
        if (!mediaControlManager.refreshPermissionState()) {
            openNotificationListenerSettings()
            return
        }

        mediaControlManager.startObserving()
        isEmbeddingModeState.value = true
        setFullscreen(true)

        try {
            startLockTask()
        } catch (_: Exception) {
        }
    }

    private fun exitEmbeddingMode() {
        try {
            stopLockTask()
        } catch (_: Exception) {
        }
        mediaControlManager.stopObserving()
        setFullscreen(false)
        isEmbeddingModeState.value = false
    }

    private fun setFullscreen(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
