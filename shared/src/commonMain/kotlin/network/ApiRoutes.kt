package network

/**
 * All API endpoint constants matching the original ApiService.kt
 * Base URL: https://digitalpassbackend.onrender.com
 */
object ApiRoutes {
    // Auth
    const val LOGIN = "/login-user"
    const val LOGOUT = "/logout"
    const val FORGOT_PASSWORD_SEND_CODE = "/send-verification-code"
    const val FORGOT_PASSWORD_VERIFY_CODE = "/verify-verification-code"
    const val UPDATE_PASSWORD = "/update-password"

    // Gate Pass
    const val APPLY_GATE_PASS = "/apply-for-gate-pass"
    const val GET_SELF_GATE_PASS = "/get-self-user-gate-pass"
    const val REMOVE_SELF_GATE_PASS = "/remove-gate-pass-by-self-user"
    const val EDIT_SELF_GATE_PASS = "/edit-gate-pass-by-self-user"
    const val GET_RECENT_GATE_PASS_LIST = "/get-recent-gate-pass-list"
    const val GET_RECENT_UPDATED_GATE_PASS = "/get-recent-updated-gate-pass"
    const val APPROVE_GATE_PASS = "/approve-gate-pass"
    const val REJECT_GATE_PASS = "/reject-gate-pass"
    const val EDIT_GATE_PASS = "/edit-gate-pass"

    // Visitor
    const val ENTER_VISITOR = "/enter-visitor"
    const val GET_ALL_MEMBER_FOR_VISITOR = "/get-all-member-for-visitor"
    const val GET_RECENT_VISITOR_LIST = "/get-recent-visitor-list"
    const val MEET_VISITOR = "/meet-visitor"
    const val EDIT_VISITOR = "/edit-visitor"
    const val GET_RECENT_UPDATED_VISITOR = "/get-recent-updated-visitor"

    // History
    const val GET_VISITOR_LIST_HISTORY = "/get-visitor-list-history"
    const val GET_GATE_PASS_LIST_HISTORY = "/get-gate-pass-list-history"

    // User Management
    const val GET_MEMBERS_FOR_USER_MANAGEMENT = "/get-members-for-user-management"
    const val ADD_NEW_USER = "/add-new-user"
    const val REMOVE_USER = "/remove-user"
    const val EDIT_USER = "/edit-user"
    const val UPLOAD_EXCEL_USERS = "/upload-excel-users"
    const val GET_LEVELED_MEMBER = "/get-leveled-member"
    const val GET_ALL_MEMBERS_FOR_LEVEL = "/get-all-members-for-level"

    // Batch Management
    const val GET_ALL_BATCHES = "/get-all-batches"
    const val ADD_NEW_BATCH = "/add-new-batch"
    const val EDIT_BATCH = "/edit-batch"
    const val REMOVE_BATCH = "/remove-batch"
    const val GET_DATA_FOR_BATCH = "/get-data-for-batch"
    const val GET_BATCHES_BASED_ON_DEPARTMENT = "/get-batches-based-on-department"

    // Campus
    const val GET_CAMPUS_AND_DEPARTMENT = "/get-campus-and-department"
    const val GET_ROLE_BASED_ON_DEPARTMENT = "/get-role-based-on-department"
    const val GET_CAMPUS_FOR_ALLOTMENT = "/get-campus-for-allotment"
    const val GET_CAMPUS_LOCATION = "/get-campus-location"
    const val SAVE_CAMPUS_LOCATION = "/save-campus-location"
    const val CREATE_CAMPUS_LOCATION = "/create-campus-location"

    // Security Allotment
    const val GET_ALLOTTED_SECURITY_GUARD = "/get-allotted-security-guard"
    const val SAVE_ALLOTTED_SECURITY_GUARD = "/save-allotted-security-guard"
    const val CHECK_PERMISSION_OF_SECURITY_GUARD = "/check-permission-of-security-guard"

    // Profile
    const val UPLOAD_PROFILE_IMAGE = "/upload-profile-image"

    // FCM
    const val STORE_FCM_TOKEN = "/store-fcm-token"
}
