package com.example.imc.data


import android.content.Context
import androidx.core.content.edit

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("imc_prefs", Context.MODE_PRIVATE)

    var activeUser: String?
        get() = prefs.getString("active_user", null)
        set(value) = prefs.edit { putString("active_user", value) }

    var lastWeight: Float
        get() = prefs.getFloat("last_weight", 0f)
        set(value) = prefs.edit { putFloat("last_weight", value) }

    var lastHeight: Float
        get() = prefs.getFloat("last_height", 0f)
        set(value) = prefs.edit { putFloat("last_height", value) }
}