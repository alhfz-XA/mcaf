package com.musiccontrol.embedding.data

import android.content.Context

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("music_control_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_SELECTED_PACKAGE = "selected_package_name"
    }

    fun saveSelectedPackage(packageName: String) {
        prefs.edit().putString(KEY_SELECTED_PACKAGE, packageName).apply()
    }

    fun getSelectedPackage(): String? {
        return prefs.getString(KEY_SELECTED_PACKAGE, null)
    }
}
