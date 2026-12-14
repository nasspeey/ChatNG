package com.chatng.app.data.local

import android.content.Context
import com.chatng.app.BuildConfig
import com.chatng.app.data.model.UserProfile
import com.google.gson.Gson

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("chatng_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    var serverUrl: String
        get() = prefs.getString("server_url", null)?.takeIf { it.isNotBlank() } ?: BuildConfig.API_BASE_URL
        set(value) {
            val trimmed = value.trim().trimEnd('/')
            val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "http://$trimmed"
            }
            prefs.edit().putString("server_url", normalized).apply()
        }

    var token: String?
        get() = prefs.getString("auth_token", null)
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    var darkMode: Boolean
        get() = prefs.getBoolean("dark_mode", false)
        set(value) = prefs.edit().putBoolean("dark_mode", value).apply()

    var cachedUser: UserProfile?
        get() {
            val raw = prefs.getString("cached_user", null) ?: return null
            return runCatching { gson.fromJson(raw, UserProfile::class.java) }.getOrNull()
        }
        set(value) {
            if (value == null) {
                prefs.edit().remove("cached_user").apply()
            } else {
                prefs.edit().putString("cached_user", gson.toJson(value)).apply()
            }
        }

    fun clearSession() {
        prefs.edit()
            .remove("auth_token")
            .remove("cached_user")
            .apply()
    }
}
