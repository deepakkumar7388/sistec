package data

import kotlinx.serialization.json.*

/**
 * SessionManager — KMP equivalent of LoginUserDataHolder.
 * Holds the logged-in user's token and profile data.
 * Supports saving/loading from platform-specific storage.
 */
object SessionManager {
    var token: String = ""
    var loginUserData: MutableMap<String, String> = mutableMapOf()

    private var settings: PlatformSettings? = null

    // All user data keys we persist (matching original app)
    private val USER_DATA_KEYS = listOf(
        "name", "email", "phone", "role", "campus", "department",
        "batch", "img", "uid", "fathername", "fatherphone"
    )

    fun init(platformSettings: PlatformSettings) {
        settings = platformSettings
    }

    val isLoggedIn: Boolean
        get() = token.isNotBlank()

    val userRole: String
        get() = loginUserData["role"] ?: ""

    val userName: String
        get() = loginUserData["name"] ?: ""

    val userEmail: String
        get() = loginUserData["email"] ?: ""

    val userPhone: String
        get() = loginUserData["phone"] ?: ""

    val userCampus: String
        get() = loginUserData["campus"] ?: ""

    val userDepartment: String
        get() = loginUserData["department"] ?: ""

    val userImg: String
        get() = loginUserData["img"] ?: ""

    /**
     * Called after successful login. Parses the response, extracts token,
     * stores everything in memory + persistent storage.
     */
    fun onLoginSuccess(responseBody: Map<String, String>) {
        val data = responseBody.toMutableMap()
        token = data.remove("token") ?: ""
        loginUserData = data
        saveState()
    }

    /**
     * Persist session to platform storage.
     */
    fun saveState() {
        val s = settings ?: return
        s.putString("token", token)
        for (key in USER_DATA_KEYS) {
            s.putString("ud_$key", loginUserData[key] ?: "")
        }
    }

    /**
     * Load session from platform storage. Returns true if a valid session was found.
     */
    fun loadState(): Boolean {
        val s = settings ?: return false
        val savedToken = s.getString("token", "")
        if (savedToken.isBlank()) return false

        token = savedToken
        val restoredData = mutableMapOf<String, String>()
        for (key in USER_DATA_KEYS) {
            restoredData[key] = s.getString("ud_$key", "")
        }
        loginUserData = restoredData
        return true
    }

    /**
     * Clear session (logout).
     */
    fun clearSession() {
        token = ""
        loginUserData.clear()
        settings?.clear()
    }

    /**
     * Generate Cloudinary image URL from img key (matching original app).
     */
    fun getImageUrl(imgKey: String?): String {
        if (imgKey.isNullOrBlank()) return ""
        return "https://res.cloudinary.com/dtdo4gzfh/image/upload/$imgKey.jpg"
    }

    /**
     * Parse error message from API error response body.
     */
    fun parseErrorMessage(errorBody: String?): String {
        if (errorBody == null) return "An unknown error occurred"
        return try {
            val json = Json.parseToJsonElement(errorBody).jsonObject
            json["message"]?.jsonPrimitive?.content ?: "An unknown error occurred"
        } catch (e: Exception) {
            "Error parsing response"
        }
    }
}
