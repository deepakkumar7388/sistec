package data

import android.content.Context
import android.content.SharedPreferences

actual class PlatformSettings(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("DigitalPassPrefs", Context.MODE_PRIVATE)

    actual fun getString(key: String, default: String): String {
        return prefs.getString(key, default) ?: default
    }

    actual fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    actual fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    actual fun clear() {
        prefs.edit().clear().apply()
    }
}
