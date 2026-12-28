package com.musiccontrol.embedding.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.session.MediaSessionManager
import android.os.Build
import com.musiccontrol.embedding.media.MediaNotificationListener

object MediaAppScanner {

    fun scanMediaApps(context: Context, hasNotificationAccess: Boolean): List<MediaAppInfo> {
        val pm = context.packageManager
        val discoveredPackages = linkedSetOf<String>()

        // 1. Query MEDIA_BUTTON Receivers
        val mediaButtonIntent = Intent(Intent.ACTION_MEDIA_BUTTON)
        val receivers = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryBroadcastReceivers(mediaButtonIntent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryBroadcastReceivers(mediaButtonIntent, 0)
        }
        receivers.forEach { info ->
            info.activityInfo?.packageName?.let { discoveredPackages.add(it) }
        }

        // 2. Query MediaSessionService & MediaBrowserService
        val serviceActions = listOf(
            "android.media.session.MediaSessionService",
            "androidx.media3.session.MediaSessionService",
            "android.media.browse.MediaBrowserService"
        )
        serviceActions.forEach { action ->
            val intent = Intent(action)
            val services = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentServices(intent, 0)
            }
            services.forEach { info ->
                info.serviceInfo?.packageName?.let { discoveredPackages.add(it) }
            }
        }

        // 3. Gabungkan dengan Active Media Sessions jika permission sudah aktif
        if (hasNotificationAccess) {
            try {
                val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
                val componentName = ComponentName(context, MediaNotificationListener::class.java)
                val activeControllers = msm.getActiveSessions(componentName)
                activeControllers.forEach { controller ->
                    discoveredPackages.add(controller.packageName)
                }
            } catch (_: SecurityException) {
                // Permission belum aktif atau dicabut
            }
        }

        // Jangan tampilkan aplikasi ini sendiri
        discoveredPackages.remove(context.packageName)

        // Konversi ke MediaAppInfo dan urutkan A-Z berdasarkan Label
        return discoveredPackages.mapNotNull { pkg ->
            try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkg, 0)
                }
                val label = pm.getApplicationLabel(appInfo).toString()
                val icon = pm.getApplicationIcon(appInfo)
                MediaAppInfo(
                    packageName = pkg,
                    label = label,
                    icon = icon
                )
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }.sortedBy { it.label.lowercase() }
    }
}
