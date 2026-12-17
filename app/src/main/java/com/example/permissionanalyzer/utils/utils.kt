package com.example.permissionanalyzer.utils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import com.example.permissionanalyzer.model.AppInfo
import com.example.permissionanalyzer.model.RiskLevel
import java.text.SimpleDateFormat
import java.util.*

/**
 * مجموعة من الوظائف المساعدة
 */
object AppUtils {

    /**
     * تحميل أيقونة التطبيق بشكل آمن
     */
    fun loadAppIcon(context: Context, packageName: String): Drawable? {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            ContextCompat.getDrawable(context, android.R.drawable.sym_def_app_icon)
        }
    }

    /**
     * تنسيق التاريخ
     */
    fun formatDate(timestamp: Long, pattern: String = "dd/MM/yyyy"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))
    }

    /**
     * تحويل حجم الملف إلى نص قابل للقراءة
     */
    fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0

        return when {
            gb >= 1 -> String.format("%.2f GB", gb)
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$bytes B"
        }
    }

    /**
     * التحقق من أن التطبيق هو تطبيق نظام
     */
    fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    }

    /**
     * الحصول على حجم التطبيق
     */
    fun getAppSize(context: Context, packageName: String): Long {
        return try {
            val info = context.packageManager.getApplicationInfo(packageName, 0)
            info.sourceDir.length
        } catch (e: Exception) {
            0L
        } as Long
    }

    /**
     * الحصول على اسم مبسط للصلاحية
     */
    fun getPermissionSimpleName(permission: String): String {
        return permission.substringAfterLast(".")
    }

    /**
     * الحصول على وصف الصلاحية
     */
    fun getPermissionDescription(context: Context, permission: String): String {
        return try {
            val pm = context.packageManager
            val info = pm.getPermissionInfo(permission, 0)
            info.loadDescription(pm)?.toString() ?: "لا يوجد وصف"
        } catch (e: Exception) {
            "غير متوفر"
        }
    }
}

/**
 * Extension Functions للسهولة
 */

/**
 * Extension لتحويل Long (timestamp) إلى تاريخ منسق
 */
fun Long.toFormattedDate(pattern: String = "dd/MM/yyyy HH:mm"): String {
    return AppUtils.formatDate(this, pattern)
}

/**
 * Extension للحصول على لون RiskLevel
 */
fun RiskLevel.getColorInt(context: Context): Int {
    return ContextCompat.getColor(context, this.colorResId)
}

/**
 * Extension للحصول على نص مترجم لـ RiskLevel
 */
fun RiskLevel.toArabicString(): String {
    return when (this) {
        RiskLevel.HIGH -> "عالي"
        RiskLevel.MEDIUM -> "متوسط"
        RiskLevel.SAFE -> "آمن"
    }
}

/**
 * Extension للتحقق من أن القائمة تحتوي على صلاحيات خطرة
 */
fun List<String>.hasDangerousPermissions(): Boolean {
    return any { permission ->
        com.example.permissionanalyzer.model.DangerousPermissions.HIGH_RISK.contains(permission) ||
                com.example.permissionanalyzer.model.DangerousPermissions.MEDIUM_RISK.contains(permission)
    }
}

/**
 * Extension للحصول على عدد الصلاحيات الخطرة
 */
fun List<String>.countDangerousPermissions(): Int {
    return count { permission ->
        com.example.permissionanalyzer.model.DangerousPermissions.HIGH_RISK.contains(permission) ||
                com.example.permissionanalyzer.model.DangerousPermissions.MEDIUM_RISK.contains(permission)
    }
}

/**
 * Constants للاستخدام في التطبيق
 */
object Constants {
    const val PREFS_NAME = "permission_analyzer_prefs"
    const val KEY_LAST_SCAN = "last_scan_time"
    const val KEY_TOTAL_SCANS = "total_scans"

    // Notification
    const val NOTIFICATION_CHANNEL_ID = "app_analyzer_channel"
    const val NOTIFICATION_ID = 1001

    // Request Codes
    const val REQUEST_PERMISSION = 100
    const val REQUEST_SETTINGS = 101
}

/**
 * SharedPreferences Helper
 */
class PreferencesHelper(context: Context) {
    private val prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    var lastScanTime: Long
        get() = prefs.getLong(Constants.KEY_LAST_SCAN, 0)
        set(value) = prefs.edit().putLong(Constants.KEY_LAST_SCAN, value).apply()

    var totalScans: Int
        get() = prefs.getInt(Constants.KEY_TOTAL_SCANS, 0)
        set(value) = prefs.edit().putInt(Constants.KEY_TOTAL_SCANS, value).apply()

    fun incrementScans() {
        totalScans++
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}

/**
 * Validator للتأكد من صحة البيانات
 */
object Validator {
    fun isValidPackageName(packageName: String): Boolean {
        return packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z0-9_]+)+[0-9a-z_]$"))
    }

    fun isValidAppInfo(appInfo: AppInfo): Boolean {
        return appInfo.appName.isNotBlank() &&
                appInfo.packageName.isNotBlank() &&
                isValidPackageName(appInfo.packageName)
    }
}

/**
 * Logger Helper (يمكن تعطيله في الإنتاج)
 */
object Logger {
    private const val TAG = "PermissionAnalyzer"
    private const val DEBUG = true // غيرها إلى false في الإنتاج

    fun d(message: String) {
        if (DEBUG) android.util.Log.d(TAG, message)
    }

    fun e(message: String, throwable: Throwable? = null) {
        if (DEBUG) android.util.Log.e(TAG, message, throwable)
    }

    fun i(message: String) {
        if (DEBUG) android.util.Log.i(TAG, message)
    }

    fun w(message: String) {
        if (DEBUG) android.util.Log.w(TAG, message)
    }
}