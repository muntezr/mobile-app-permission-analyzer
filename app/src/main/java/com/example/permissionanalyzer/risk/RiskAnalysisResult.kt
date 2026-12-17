package com.example.permissionanalyzer.risk

/**
 * نموذج شامل لنتيجة تحليل المخاطر
 */
data class RiskAnalysisResult(
    // معلومات التطبيق
    val packageName: String,
    val appName: String,

    // النقاط
    val totalScore: Int,
    val baseScore: Int,
    val categoryScore: Int,
    val suspiciousScore: Int,

    // مستوى الخطر
    val riskLevel: String,
    val securityGrade: String,

    // معلومات الفئة
    val appCategory: RiskAnalyzer.AppCategory,

    // إحصائيات الأذونات
    val totalPermissions: Int,
    val highRiskCount: Int,
    val mediumRiskCount: Int,
    val lowRiskCount: Int,
    val unknownRiskCount: Int,

    // الأذونات المشبوهة
    val suspiciousPermissions: List<RiskAnalyzer.SuspiciousPermission>,

    // التوصيات
    val recommendations: List<String>,

    // معلومات إضافية
    val isSystemApp: Boolean,

    // حالة التحليل
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
) {
    /**
     * هل التطبيق خطير؟
     */
    val isDangerous: Boolean
        get() = totalScore >= 100 || suspiciousPermissions.isNotEmpty()

    /**
     * هل يُنصح بإلغاء التثبيت؟
     */
    val shouldUninstall: Boolean
        get() = totalScore >= 150 ||
                suspiciousPermissions.any {
                    it.severity == RiskAnalyzer.SuspiciousSeverity.CRITICAL
                }

    /**
     * نسبة الخطر (0-100%)
     */
    val riskPercentage: Int
        get() = ((totalScore.toFloat() / 200f) * 100).toInt().coerceIn(0, 100)

    /**
     * لون مستوى الخطر
     */
    val riskColorResId: Int
        get() = when {
            totalScore >= 150 -> android.R.color.holo_red_dark
            totalScore >= 100 -> android.R.color.holo_red_light
            totalScore >= 60 -> android.R.color.holo_orange_dark
            totalScore >= 30 -> android.R.color.holo_orange_light
            else -> android.R.color.holo_green_dark
        }

    /**
     * أيقونة مستوى الخطر
     */
    val riskIcon: String
        get() = when {
            totalScore >= 150 -> "🔴"
            totalScore >= 100 -> "🟠"
            totalScore >= 60 -> "🟡"
            totalScore >= 30 -> "🟢"
            else -> "✅"
        }

    /**
     * ملخص سريع
     */
    val summary: String
        get() = buildString {
            append("$riskIcon $riskLevel\n")
            append("النقاط: $totalScore | الدرجة: $securityGrade\n")
            append("$totalPermissions إذن ($highRiskCount عالي، $mediumRiskCount متوسط)")
            if (suspiciousPermissions.isNotEmpty()) {
                append("\n⚠️ ${suspiciousPermissions.size} أذونات مشبوهة!")
            }
        }

    /**
     * تقرير مفصّل
     */
    val detailedReport: String
        get() = buildString {
            appendLine("📊 تقرير تحليل المخاطر")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("📱 التطبيق: $appName")
            appendLine("📦 الحزمة: $packageName")
            appendLine("🏷️ الفئة: ${appCategory.name}")
            appendLine()

            appendLine("📈 النقاط:")
            appendLine("  • النقاط الإجمالية: $totalScore")
            appendLine("  • النقاط الأساسية: $baseScore")
            appendLine("  • نقاط الفئة: $categoryScore")
            appendLine("  • نقاط الشك: $suspiciousScore")
            appendLine("  • درجة الأمان: $securityGrade")
            appendLine("  • نسبة الخطر: $riskPercentage%")
            appendLine()

            appendLine("🔐 الأذونات:")
            appendLine("  • الإجمالي: $totalPermissions")
            appendLine("  • عالية الخطورة: $highRiskCount")
            appendLine("  • متوسطة الخطورة: $mediumRiskCount")
            appendLine("  • منخفضة الخطورة: $lowRiskCount")
            if (unknownRiskCount > 0) {
                appendLine("  • غير معروفة: $unknownRiskCount")
            }
            appendLine()

            if (suspiciousPermissions.isNotEmpty()) {
                appendLine("⚠️ أذونات مشبوهة (${suspiciousPermissions.size}):")
                suspiciousPermissions.forEach { sp ->
                    val severityIcon = when (sp.severity) {
                        RiskAnalyzer.SuspiciousSeverity.CRITICAL -> "🔴"
                        RiskAnalyzer.SuspiciousSeverity.HIGH -> "🟠"
                        RiskAnalyzer.SuspiciousSeverity.MEDIUM -> "🟡"
                        RiskAnalyzer.SuspiciousSeverity.LOW -> "🟢"
                    }
                    appendLine("  $severityIcon ${sp.permission.substringAfterLast(".")}")
                    appendLine("     → ${sp.reason}")
                }
                appendLine()
            }

            appendLine("💡 التوصيات:")
            recommendations.forEach { rec ->
                appendLine("  $rec")
            }
        }

    companion object {
        /**
         * إنشاء نتيجة خطأ
         */
        fun error(message: String): RiskAnalysisResult {
            return RiskAnalysisResult(
                packageName = "",
                appName = "",
                totalScore = 0,
                baseScore = 0,
                categoryScore = 0,
                suspiciousScore = 0,
                riskLevel = "خطأ",
                securityGrade = "N/A",
                appCategory = RiskAnalyzer.AppCategory.UNKNOWN,
                totalPermissions = 0,
                highRiskCount = 0,
                mediumRiskCount = 0,
                lowRiskCount = 0,
                unknownRiskCount = 0,
                suspiciousPermissions = emptyList(),
                recommendations = listOf(message),
                isSystemApp = false,
                isSuccess = false,
                errorMessage = message
            )
        }
    }
}