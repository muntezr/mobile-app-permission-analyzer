package com.example.permissionanalyzer.apk

import com.example.permissionanalyzer.model.ApkInfo

/**
 * نموذج نتيجة تحليل ملف APK
 */
data class ApkAnalysisResult(
    // حالة التحليل
    val isSuccess: Boolean,
    val errorMessage: String? = null,

    // معلومات APK
    val apkInfo: ApkInfo? = null,

    // تحليل المخاطر
    val riskScore: Int = 0,
    val riskLevel: String = "",
    val securityGrade: String = "",

    // إحصائيات الأذونات
    val highRiskPermissions: Int = 0,
    val mediumRiskPermissions: Int = 0,
    val lowRiskPermissions: Int = 0,

    // الأذونات المشبوهة
    val suspiciousPermissions: List<String> = emptyList(),

    // التوصيات
    val recommendations: List<String> = emptyList()
) {
    /**
     * هل التطبيق خطير؟
     */
    val isDangerous: Boolean
        get() = riskScore >= 100

    /**
     * هل يُنصح بعدم التثبيت؟
     */
    val shouldNotInstall: Boolean
        get() = riskScore >= 150 || suspiciousPermissions.isNotEmpty()

    /**
     * نسبة الخطر (0-100%)
     */
    val riskPercentage: Int
        get() = ((riskScore.toFloat() / 200f) * 100).toInt().coerceIn(0, 100)

    /**
     * لون مستوى الخطر
     */
    val riskColorResId: Int
        get() = when {
            riskScore >= 150 -> android.R.color.holo_red_dark
            riskScore >= 100 -> android.R.color.holo_red_light
            riskScore >= 60 -> android.R.color.holo_orange_dark
            riskScore >= 30 -> android.R.color.holo_orange_light
            else -> android.R.color.holo_green_dark
        }

    /**
     * أيقونة مستوى الخطر
     */
    val riskIcon: String
        get() = when {
            riskScore >= 150 -> "🔴"
            riskScore >= 100 -> "🟠"
            riskScore >= 60 -> "🟡"
            riskScore >= 30 -> "🟢"
            else -> "✅"
        }

    /**
     * ملخص سريع
     */
    val summary: String
        get() = buildString {
            if (isSuccess && apkInfo != null) {
                append("$riskIcon $riskLevel\n")
                append("النقاط: $riskScore | الدرجة: $securityGrade\n")
                append("${apkInfo.permissionsCount} إذن ")
                append("($highRiskPermissions عالي، $mediumRiskPermissions متوسط)")
                if (suspiciousPermissions.isNotEmpty()) {
                    append("\n⚠️ ${suspiciousPermissions.size} أذونات مشبوهة!")
                }
            } else {
                append("❌ فشل التحليل: $errorMessage")
            }
        }

    /**
     * تقرير مفصّل
     */
    val detailedReport: String
        get() = buildString {
            if (!isSuccess || apkInfo == null) {
                append("❌ فشل التحليل\n")
                append("السبب: $errorMessage")
                return@buildString
            }

            appendLine("📊 تقرير تحليل ملف APK")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("📱 معلومات التطبيق:")
            appendLine("  • الاسم: ${apkInfo.appName}")
            appendLine("  • الحزمة: ${apkInfo.packageName}")
            appendLine("  • الإصدار: ${apkInfo.versionName} (${apkInfo.versionCode})")
            appendLine("  • الحجم: ${apkInfo.readableFileSize}")
            appendLine()

            appendLine("🔧 معلومات البناء:")
            appendLine("  • الحد الأدنى SDK: ${apkInfo.minSdkVersion}")
            appendLine("  • المستهدف SDK: ${apkInfo.targetSdkVersion}")
            if (apkInfo.compileSdkVersion != null) {
                appendLine("  • SDK المستخدم: ${apkInfo.compileSdkVersion}")
            }
            appendLine()

            appendLine("📈 تحليل المخاطر:")
            appendLine("  • النقاط الإجمالية: $riskScore")
            appendLine("  • مستوى الخطر: $riskLevel")
            appendLine("  • درجة الأمان: $securityGrade")
            appendLine("  • نسبة الخطر: $riskPercentage%")
            appendLine()

            appendLine("🔐 الأذونات (${apkInfo.permissionsCount}):")
            appendLine("  • عالية الخطورة: $highRiskPermissions")
            appendLine("  • متوسطة الخطورة: $mediumRiskPermissions")
            appendLine("  • منخفضة الخطورة: $lowRiskPermissions")
            appendLine()

            if (suspiciousPermissions.isNotEmpty()) {
                appendLine("⚠️ أذونات مشبوهة (${suspiciousPermissions.size}):")
                suspiciousPermissions.forEach { perm ->
                    appendLine("  🔴 ${perm.substringAfterLast(".")}")
                }
                appendLine()
            }

            if (apkInfo.totalComponents > 0) {
                appendLine("🧩 المكونات (${apkInfo.totalComponents}):")
                if (apkInfo.activities.isNotEmpty()) {
                    appendLine("  • الأنشطة: ${apkInfo.activities.size}")
                }
                if (apkInfo.services.isNotEmpty()) {
                    appendLine("  • الخدمات: ${apkInfo.services.size}")
                }
                if (apkInfo.receivers.isNotEmpty()) {
                    appendLine("  • المستقبلات: ${apkInfo.receivers.size}")
                }
                if (apkInfo.providers.isNotEmpty()) {
                    appendLine("  • المزودات: ${apkInfo.providers.size}")
                }
                appendLine()
            }

            if (apkInfo.signatureInfo != null) {
                appendLine("🔏 معلومات التوقيع:")
                appendLine("  • الخوارزمية: ${apkInfo.signatureInfo.algorithm}")
                appendLine("  • MD5: ${apkInfo.signatureInfo.md5}")
                appendLine("  • SHA-1: ${apkInfo.signatureInfo.sha1}")
                appendLine()
            }

            appendLine("💡 التوصيات:")
            recommendations.forEach { rec ->
                appendLine("  $rec")
            }
        }

    /**
     * هل يمكن التثبيت بأمان؟
     */
    val canInstallSafely: Boolean
        get() = isSuccess && riskScore < 100 && suspiciousPermissions.isEmpty()

    companion object {
        /**
         * إنشاء نتيجة خطأ
         */
        fun error(message: String): ApkAnalysisResult {
            return ApkAnalysisResult(
                isSuccess = false,
                errorMessage = message
            )
        }

        /**
         * إنشاء نتيجة ناجحة
         */
        fun success(
            apkInfo: ApkInfo,
            riskScore: Int,
            riskLevel: String,
            securityGrade: String,
            highRisk: Int,
            mediumRisk: Int,
            lowRisk: Int,
            suspicious: List<String>,
            recommendations: List<String>
        ): ApkAnalysisResult {
            return ApkAnalysisResult(
                isSuccess = true,
                apkInfo = apkInfo,
                riskScore = riskScore,
                riskLevel = riskLevel,
                securityGrade = securityGrade,
                highRiskPermissions = highRisk,
                mediumRiskPermissions = mediumRisk,
                lowRiskPermissions = lowRisk,
                suspiciousPermissions = suspicious,
                recommendations = recommendations
            )
        }
    }
}