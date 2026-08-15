package data

/**
 * expect declaration for platform-specific key-value persistence.
 * Android: SharedPreferences, iOS: NSUserDefaults
 */
expect class PlatformSettings {
    fun getString(key: String, default: String): String
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun clear()
}
