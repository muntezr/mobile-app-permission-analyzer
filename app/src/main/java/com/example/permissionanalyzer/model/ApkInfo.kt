package com.example.permissionanalyzer.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * نموذج معلومات ملف APK
 */
@Parcelize
data class ApkInfo(
    // المعلومات الأساسية
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,

    // حجم الملف
    val fileSizeBytes: Long,
    val filePath: String,

    // معلومات البناء
    val minSdkVersion: Int,
    val targetSdkVersion: Int,
    val compileSdkVersion: Int? = null,

    // الأذونات
    val permissions: List<String>,
    val permissionsCount: Int = permissions.size,

    // المكونات
    val activities: List<String> = emptyList(),
    val services: List<String> = emptyList(),
    val receivers: List<String> = emptyList(),
    val providers: List<String> = emptyList(),

    // معلومات إضافية
    val applicationIcon: ByteArray? = null,
    val isSystemApp: Boolean = false,
    val installLocation: String? = null,

    // Signature
    val signatureInfo: SignatureInfo? = null
) : Parcelable {

    /**
     * حجم الملف بصيغة قابلة للقراءة
     */
    val readableFileSize: String
        get() = formatFileSize(fileSizeBytes)

    /**
     * إجمالي المكونات
     */
    val totalComponents: Int
        get() = activities.size + services.size + receivers.size + providers.size

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 * 1024 ->
                String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024))
            bytes >= 1024 * 1024 ->
                String.format("%.2f MB", bytes / (1024.0 * 1024))
            bytes >= 1024 ->
                String.format("%.2f KB", bytes / 1024.0)
            else -> "$bytes B"
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ApkInfo

        if (packageName != other.packageName) return false
        if (versionCode != other.versionCode) return false

        return true
    }

    override fun hashCode(): Int {
        var result = packageName.hashCode()
        result = 31 * result + versionCode.hashCode()
        return result
    }
}

/**
 * معلومات التوقيع الرقمي
 */
@Parcelize
data class SignatureInfo(
    val algorithm: String,
    val md5: String,
    val sha1: String,
    val sha256: String
) : Parcelable