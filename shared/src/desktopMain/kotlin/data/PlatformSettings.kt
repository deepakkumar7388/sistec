package data

import java.util.prefs.Preferences

actual class PlatformSettings {
    private val prefs = Preferences.userRoot().node("DigitalPassKMP")

    actual fun getString(key: String, default: String): String {
        return prefs.get(key, default)
    }

    actual fun putString(key: String, value: String) {
        prefs.put(key, value)
    }

    actual fun remove(key: String) {
        prefs.remove(key)
    }

    actual fun clear() {
        prefs.clear()
    }
}
