package com.example.permissionanalyzer.risk

import com.example.permissionanalyzer.model.RiskLevel

/**
 * مصدر موحّد لتقييم خطورة الصلاحيات على مستوى التطبيق كله.
 */
object PermissionRiskEvaluator {

    enum class PermissionRiskLevel {
        HIGH, MEDIUM, LOW
    }

    data class PermissionSummary(
        val highRiskCount: Int,
        val mediumRiskCount: Int,
        val lowRiskCount: Int
    ) {
        val dangerousCount: Int
            get() = highRiskCount
    }

    data class AppRiskSummary(
        val riskLevel: RiskLevel,
        val permissions: PermissionSummary
    )

    fun evaluatePermission(permission: String): PermissionRiskLevel {
        return when (PermissionClassifier.getPermissionRiskLevel(permission)) {
            PermissionClassifier.RiskLevel.HIGH -> PermissionRiskLevel.HIGH
            PermissionClassifier.RiskLevel.MEDIUM -> PermissionRiskLevel.MEDIUM
            PermissionClassifier.RiskLevel.LOW,
            PermissionClassifier.RiskLevel.UNKNOWN -> PermissionRiskLevel.LOW
        }
    }

    fun summarizePermissions(permissions: List<String>): PermissionSummary {
        var high = 0
        var medium = 0
        var low = 0

        permissions.forEach { permission ->
            when (evaluatePermission(permission)) {
                PermissionRiskLevel.HIGH -> high++
                PermissionRiskLevel.MEDIUM -> medium++
                PermissionRiskLevel.LOW -> low++
            }
        }

        return PermissionSummary(
            highRiskCount = high,
            mediumRiskCount = medium,
            lowRiskCount = low
        )
    }

    fun evaluateAppRisk(permissions: List<String>): AppRiskSummary {
        val summary = summarizePermissions(permissions)
        val overallRisk = when {
            summary.highRiskCount >= 1 -> RiskLevel.HIGH
            summary.mediumRiskCount >= 2 -> RiskLevel.MEDIUM
            summary.mediumRiskCount >= 1 -> RiskLevel.MEDIUM
            else -> RiskLevel.SAFE
        }

        return AppRiskSummary(
            riskLevel = overallRisk,
            permissions = summary
        )
    }
}
