package com.example.permissionanalyzer.risk

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager

/**
 * محرك تحليل المخاطر الشامل
 * يحلل التطبيقات ويكشف الأذونات المشبوهة
 */
class RiskAnalyzer(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    /**
     * تحليل شامل للتطبيق
     */
    fun analyzeApp(packageName: String): RiskAnalysisResult {
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            val appInfo = packageManager.getApplicationInfo(packageName, 0)

            analyzeAppWithInfo(packageInfo, appInfo)
        } catch (e: Exception) {
            RiskAnalysisResult.error("فشل تحليل التطبيق: ${e.message}")
        }
    }

    /**
     * تحليل التطبيق مع معلومات PackageInfo
     */
    fun analyzeAppWithInfo(packageInfo: PackageInfo, appInfo: ApplicationInfo): RiskAnalysisResult {
        val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
        val appName = packageManager.getApplicationLabel(appInfo).toString()
        val appCategory = detectAppCategory(packageInfo, appInfo)

        // حساب النقاط الأساسية
        val baseScore = calculateBaseScore(permissions)

        // حساب النقاط الإضافية
        val categoryScore = calculateCategoryRiskScore(appCategory)

        // اكتشاف الأذونات المشبوهة
        val suspiciousPermissions = detectSuspiciousPermissions(
            permissions,
            appCategory,
            appName
        )

        // حساب النقاط الإضافية للأذونات المشبوهة
        val suspiciousScore = suspiciousPermissions.size * 15 // 15 نقطة لكل إذن مشبوه

        // النتيجة النهائية
        val totalScore = baseScore + categoryScore + suspiciousScore

        // تحديد مستوى الخطر النهائي
        val finalRiskLevel = determineRiskLevel(totalScore, suspiciousPermissions.size)

        // تصنيف الأذونات
        val categorizedPermissions = categorizePermissions(permissions)

        return RiskAnalysisResult(
            packageName = packageInfo.packageName,
            appName = appName,
            totalScore = totalScore,
            baseScore = baseScore,
            categoryScore = categoryScore,
            suspiciousScore = suspiciousScore,
            riskLevel = finalRiskLevel,
            appCategory = appCategory,
            totalPermissions = permissions.size,
            highRiskCount = categorizedPermissions.high.size,
            mediumRiskCount = categorizedPermissions.medium.size,
            lowRiskCount = categorizedPermissions.low.size,
            unknownRiskCount = categorizedPermissions.unknown.size,
            suspiciousPermissions = suspiciousPermissions,
            recommendations = generateRecommendations(totalScore, suspiciousPermissions),
            securityGrade = calculateSecurityGrade(totalScore),
            isSystemApp = isSystemApp(appInfo)
        )
    }

    /**
     * حساب النقاط الأساسية من الأذونات
     */
    private fun calculateBaseScore(permissions: List<String>): Int {
        return permissions.sumOf { permission ->
            PermissionClassifier.getPermissionScore(permission)
        }
    }

    /**
     * حساب نقاط إضافية بناءً على فئة التطبيق
     */
    private fun calculateCategoryRiskScore(category: AppCategory): Int {
        return when (category) {
            AppCategory.GAME -> 5 // الألعاب عادة لا تحتاج أذونات كثيرة
            AppCategory.UTILITY -> 10
            AppCategory.SOCIAL -> 15
            AppCategory.COMMUNICATION -> 20
            AppCategory.FINANCE -> 25 // التطبيقات المالية مهمة
            AppCategory.HEALTH -> 20
            AppCategory.SECURITY -> 30
            AppCategory.SYSTEM -> 35
            AppCategory.UNKNOWN -> 10
        }
    }

    /**
     * كشف فئة التطبيق
     */
    private fun detectAppCategory(packageInfo: PackageInfo, appInfo: ApplicationInfo): AppCategory {
        val packageName = packageInfo.packageName.lowercase()
        val appName = packageManager.getApplicationLabel(appInfo).toString().lowercase()

        return when {
            // ألعاب
            packageName.contains("game") ||
                    packageName.contains("play") ||
                    appName.contains("game") -> AppCategory.GAME

            // اتصالات
            packageName.contains("whatsapp") ||
                    packageName.contains("telegram") ||
                    packageName.contains("messenger") ||
                    packageName.contains("viber") ||
                    packageName.contains("sms") ||
                    packageName.contains("phone") ||
                    packageName.contains("call") ||
                    packageName.contains("dialer") -> AppCategory.COMMUNICATION

            // وسائل التواصل
            packageName.contains("facebook") ||
                    packageName.contains("instagram") ||
                    packageName.contains("twitter") ||
                    packageName.contains("snapchat") ||
                    packageName.contains("tiktok") ||
                    packageName.contains("social") -> AppCategory.SOCIAL

            // مالية
            packageName.contains("bank") ||
                    packageName.contains("wallet") ||
                    packageName.contains("payment") ||
                    packageName.contains("finance") ||
                    packageName.contains("pay") -> AppCategory.FINANCE

            // صحة
            packageName.contains("health") ||
                    packageName.contains("fitness") ||
                    packageName.contains("medical") ||
                    packageName.contains("doctor") -> AppCategory.HEALTH

            // أدوات
            packageName.contains("tool") ||
                    packageName.contains("utility") ||
                    packageName.contains("cleaner") ||
                    packageName.contains("battery") ||
                    packageName.contains("boost") ||
                    packageName.contains("flashlight") ||
                    packageName.contains("calculator") -> AppCategory.UTILITY

            // أمان
            packageName.contains("security") ||
                    packageName.contains("antivirus") ||
                    packageName.contains("vpn") ||
                    packageName.contains("firewall") -> AppCategory.SECURITY

            // نظام
            isSystemApp(appInfo) ||
                    packageName.startsWith("com.android") ||
                    packageName.startsWith("com.google") -> AppCategory.SYSTEM

            else -> AppCategory.UNKNOWN
        }
    }

    /**
     * كشف الأذونات المشبوهة بناءً على نوع التطبيق
     */
    private fun detectSuspiciousPermissions(
        permissions: List<String>,
        category: AppCategory,
        appName: String
    ): List<SuspiciousPermission> {
        val suspicious = mutableListOf<SuspiciousPermission>()

        permissions.forEach { permission ->
            val reason = getSuspiciousReason(permission, category, appName)
            if (reason != null) {
                suspicious.add(
                    SuspiciousPermission(
                        permission = permission,
                        reason = reason,
                        severity = getSuspiciousSeverity(permission)
                    )
                )
            }
        }

        return suspicious
    }

    /**
     * تحديد سبب الشك في الإذن
     */
    private fun getSuspiciousReason(
        permission: String,
        category: AppCategory,
        appName: String
    ): String? {
        return when (category) {
            AppCategory.GAME -> {
                when {
                    "CAMERA" in permission -> "لماذا تحتاج لعبة للكاميرا؟"
                    "LOCATION" in permission -> "لماذا تحتاج لعبة لموقعك الدقيق؟"
                    "READ_CONTACTS" in permission -> "لماذا تحتاج لعبة لجهات الاتصال؟"
                    "SMS" in permission -> "لماذا تحتاج لعبة للرسائل؟"
                    "CALL" in permission -> "لماذا تحتاج لعبة لإجراء المكالمات؟"
                    "RECORD_AUDIO" in permission -> "لماذا تحتاج لعبة للميكروفون؟"
                    else -> null
                }
            }

            AppCategory.UTILITY -> {
                when {
                    // مصباح يدوي
                    appName.contains("flash") || appName.contains("torch") -> {
                        when {
                            "LOCATION" in permission -> "لماذا يحتاج المصباح لموقعك؟"
                            "CAMERA" in permission && "FLASHLIGHT" !in permission ->
                                "لماذا يحتاج المصباح للكاميرا؟"
                            "READ_CONTACTS" in permission -> "لماذا يحتاج المصباح لجهات الاتصال؟"
                            "SMS" in permission -> "لماذا يحتاج المصباح للرسائل؟"
                            else -> null
                        }
                    }
                    // منظف أو محسّن
                    appName.contains("clean") || appName.contains("boost") -> {
                        when {
                            "CAMERA" in permission -> "لماذا يحتاج المنظف للكاميرا؟"
                            "SMS" in permission -> "لماذا يحتاج المنظف للرسائل؟"
                            "CALL" in permission -> "لماذا يحتاج المنظف للمكالمات؟"
                            else -> null
                        }
                    }
                    else -> null
                }
            }

            AppCategory.SOCIAL, AppCategory.COMMUNICATION -> {
                when {
                    "INSTALL_PACKAGES" in permission ->
                        "لماذا يحتاج تطبيق التواصل لتثبيت برامج؟"
                    "SYSTEM_ALERT_WINDOW" in permission ->
                        "قد يُستخدم لهجمات التصيّد"
                    else -> null
                }
            }

            AppCategory.FINANCE -> {
                when {
                    "SYSTEM_ALERT_WINDOW" in permission ->
                        "خطير جداً - قد يسرق معلومات بطاقتك!"
                    "RECORD_AUDIO" in permission ->
                        "لماذا يحتاج التطبيق المالي للميكروفون؟"
                    else -> null
                }
            }

            else -> null
        }
    }

    /**
     * تحديد شدة الخطورة للإذن المشبوه
     */
    private fun getSuspiciousSeverity(permission: String): SuspiciousSeverity {
        return when {
            "INSTALL" in permission ||
                    "DELETE" in permission ||
                    "SYSTEM_ALERT" in permission && "FINANCE" in permission ->
                SuspiciousSeverity.CRITICAL

            "CAMERA" in permission ||
                    "LOCATION" in permission ||
                    "SMS" in permission ||
                    "CALL" in permission ->
                SuspiciousSeverity.HIGH

            "CONTACTS" in permission ||
                    "STORAGE" in permission ->
                SuspiciousSeverity.MEDIUM

            else -> SuspiciousSeverity.LOW
        }
    }

    /**
     * تحديد مستوى الخطر النهائي
     */
    private fun determineRiskLevel(score: Int, suspiciousCount: Int): String {
        return when {
            suspiciousCount >= 3 -> "خطر شديد"
            score >= 150 -> "خطر عالي جداً"
            score >= 100 -> "خطر عالي"
            score >= 60 -> "خطر متوسط"
            score >= 30 -> "خطر منخفض"
            else -> "آمن"
        }
    }

    /**
     * تصنيف الأذونات حسب المستوى
     */
    private fun categorizePermissions(permissions: List<String>): CategorizedPermissions {
        val high = mutableListOf<String>()
        val medium = mutableListOf<String>()
        val low = mutableListOf<String>()
        val unknown = mutableListOf<String>()

        permissions.forEach { permission ->
            when (PermissionClassifier.getPermissionRiskLevel(permission)) {
                PermissionClassifier.RiskLevel.HIGH -> high.add(permission)
                PermissionClassifier.RiskLevel.MEDIUM -> medium.add(permission)
                PermissionClassifier.RiskLevel.LOW -> low.add(permission)
                PermissionClassifier.RiskLevel.UNKNOWN -> unknown.add(permission)
            }
        }

        return CategorizedPermissions(high, medium, low, unknown)
    }

    /**
     * توليد التوصيات الأمنية
     */
    private fun generateRecommendations(score: Int, suspicious: List<SuspiciousPermission>): List<String> {
        val recommendations = mutableListOf<String>()

        when {
            suspicious.isNotEmpty() -> {
                recommendations.add("⚠️ تحذير: هذا التطبيق يطلب أذونات مشبوهة!")
                suspicious.forEach {
                    recommendations.add("• ${it.reason}")
                }
            }

            score >= 150 -> {
                recommendations.add("🔴 خطر عالي جداً - يُنصح بإلغاء التثبيت فوراً")
                recommendations.add("• هذا التطبيق يطلب أذونات خطيرة جداً")
                recommendations.add("• راجع الأذونات في الإعدادات")
            }

            score >= 100 -> {
                recommendations.add("🟠 خطر عالي - استخدم بحذر شديد")
                recommendations.add("• تحقق من ضرورة جميع الأذونات")
                recommendations.add("• راقب سلوك التطبيق")
            }

            score >= 60 -> {
                recommendations.add("🟡 خطر متوسط - انتبه عند الاستخدام")
                recommendations.add("• راجع الأذونات الممنوحة")
                recommendations.add("• تأكد من مصدر التطبيق")
            }

            else -> {
                recommendations.add("🟢 التطبيق آمن نسبياً")
                recommendations.add("• الأذونات معقولة")
            }
        }

        return recommendations
    }

    /**
     * حساب درجة الأمان (من A إلى F)
     */
    private fun calculateSecurityGrade(score: Int): String {
        return when {
            score >= 150 -> "F"
            score >= 120 -> "D"
            score >= 90 -> "C"
            score >= 60 -> "B"
            score >= 30 -> "A"
            else -> "A+"
        }
    }

    /**
     * التحقق من أن التطبيق تطبيق نظام
     */
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    }

    /**
     * فئات التطبيقات
     */
    enum class AppCategory {
        GAME,
        COMMUNICATION,
        SOCIAL,
        FINANCE,
        HEALTH,
        UTILITY,
        SECURITY,
        SYSTEM,
        UNKNOWN
    }

    /**
     * شدة الخطورة للأذونات المشبوهة
     */
    enum class SuspiciousSeverity {
        CRITICAL, HIGH, MEDIUM, LOW
    }

    /**
     * الأذونات المصنفة
     */
    data class CategorizedPermissions(
        val high: List<String>,
        val medium: List<String>,
        val low: List<String>,
        val unknown: List<String>
    )

    /**
     * إذن مشبوه
     */
    data class SuspiciousPermission(
        val permission: String,
        val reason: String,
        val severity: SuspiciousSeverity
    )
}