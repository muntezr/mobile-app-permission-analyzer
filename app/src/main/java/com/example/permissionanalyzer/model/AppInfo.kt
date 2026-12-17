package com.example.permissionanalyzer.model

/**
 * نموذج معلومات التطبيق - محسّن للأداء
 * تم إزالة Drawable لتوفير الذاكرة
 */
data class AppInfo(
    val appName: String,
    val packageName: String,
    val riskLevel: RiskLevel,
    val permissions: List<String>,
    val dangerousPermissionsCount: Int = 0,
    val normalPermissionsCount: Int = 0,
    val isSystemApp: Boolean = false
)

enum class RiskLevel(val value: Int, val colorResId: Int) {
    SAFE(0, android.R.color.holo_green_dark),
    MEDIUM(1, android.R.color.holo_orange_dark),
    HIGH(2, android.R.color.holo_red_dark)
}

/**
 * فئات الصلاحيات الخطرة - لتحسين الخوارزمية
 */
object DangerousPermissions {
    val HIGH_RISK = setOf(
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.READ_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG",
        "android.permission.PROCESS_OUTGOING_CALLS"
    )

    val MEDIUM_RISK = setOf(
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
        "android.permission.READ_PHONE_STATE",
        "android.permission.GET_ACCOUNTS",
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR"
    )
}
