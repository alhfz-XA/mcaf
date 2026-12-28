package com.musiccontrol.embedding.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaControlManager(private val context: Context) {

    private val mediaSessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val listenerComponent =
        ComponentName(context, MediaNotificationListener::class.java)

    private var activeController: MediaController? = null
    private var targetPackageName: String? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _hasPermission = MutableStateFlow(isNotificationServiceEnabled())
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            _isPlaying.value = state?.state == PlaybackState.STATE_PLAYING
        }

        override fun onSessionDestroyed() {
            activeController = null
            _isPlaying.value = false
            reconnect()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            updateActiveController(controllers)
        }

    fun isNotificationServiceEnabled(): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabledListeners.contains(listenerComponent.flattenToString())
    }

    fun refreshPermissionState(): Boolean {
        val granted = isNotificationServiceEnabled()
        _hasPermission.value = granted
        return granted
    }

    fun startObserving(packageName: String) {
        targetPackageName = packageName
        if (!refreshPermissionState()) return

        try {
            mediaSessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            mediaSessionManager.addOnActiveSessionsChangedListener(
                sessionsChangedListener,
                listenerComponent
            )
            val controllers = mediaSessionManager.getActiveSessions(listenerComponent)
            updateActiveController(controllers)
        } catch (_: SecurityException) {
            _hasPermission.value = false
        }
    }

    fun stopObserving() {
        try {
            mediaSessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        } catch (_: Exception) {
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
    }

    private fun reconnect() {
        val pkg = targetPackageName ?: return
        startObserving(pkg)
    }

    private fun updateActiveController(controllers: List<MediaController>?) {
        val pkg = targetPackageName ?: return
        val matched = controllers?.firstOrNull { it.packageName == pkg }

        if (matched?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = matched
            activeController?.registerCallback(controllerCallback)
        }

        val state = activeController?.playbackState?.state
        _isPlaying.value = state == PlaybackState.STATE_PLAYING
    }

    fun playPause() {
        val controller = activeController
        if (controller != null) {
            val state = controller.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY)
            launchTargetAppIfNeeded()
            reconnect()
        }
    }

    fun skipToNext() {
        val controller = activeController
        if (controller != null) {
            controller.transportControls.skipToNext()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            reconnect()
        }
    }

    fun skipToPrevious() {
        val controller = activeController
        if (controller != null) {
            controller.transportControls.skipToPrevious()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            reconnect()
        }
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val eventTime = SystemClock.uptimeMillis()
        val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
        val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
        audioManager.dispatchMediaKeyEvent(downEvent)
        audioManager.dispatchMediaKeyEvent(upEvent)
    }

    private fun launchTargetAppIfNeeded() {
        val pkg = targetPackageName ?: return
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            }
        } catch (_: Exception) {
        }
    }
}
