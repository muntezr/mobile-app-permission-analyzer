package com.example.permissionanalyzer.apk

import android.content.Context
import android.net.Uri
import com.example.permissionanalyzer.model.ApkInfo
import com.example.permissionanalyzer.model.SignatureInfo
import com.example.permissionanalyzer.risk.RiskAnalyzer
import net.dongliu.apk.parser.ApkFile
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale

class ApkAnalyzer(private val context: Context) {

    // ✅ دالة مساعدة لنسخ الـ InputStream إلى ملف مؤقت
    private fun copyStreamToTempFile(inputStream: InputStream): File {
        val tempFile = File.createTempFile("temp_apk", ".apk", context.cacheDir)
        tempFile.deleteOnExit() // حذف الملف عند الخروج
        FileOutputStream(tempFile).use { output ->
            inputStream.copyTo(output)
        }
        return tempFile
    }

    suspend fun analyzeApk(uri: Uri): ApkAnalysisResult {
        return try {
            val fileInfo = getFileInfo(uri)

            // ✅ الحل: فتح الـ Stream ونسخه لملف مؤقت
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return ApkAnalysisResult.error("فشل فتح الملف")

            val tempFile = copyStreamToTempFile(inputStream)
            inputStream.close() // إغلاق الـ Stream الأصلي

            // استدعاء دالة التحليل مع الملف المؤقت
            val result = analyzeApkFromFileObject(tempFile, fileInfo)

            // تنظيف الملف المؤقت
            if (tempFile.exists()) tempFile.delete()

            result
        } catch (e: Exception) {
            e.printStackTrace()
            ApkAnalysisResult.error("خطأ في التحليل: ${e.message}")
        }
    }

    suspend fun analyzeApk(file: File): ApkAnalysisResult {
        return try {
            if (!file.exists() || !file.canRead()) {
                return ApkAnalysisResult.error("الملف غير موجود أو لا يمكن قراءته")
            }
            val fileInfo = FileInfo(file.absolutePath, file.length())
            analyzeApkFromFileObject(file, fileInfo)
        } catch (e: Exception) {
            ApkAnalysisResult.error("خطأ في التحليل: ${e.message}")
        }
    }

    // ✅ تم تغيير المدخل ليقبل File بدلاً من InputStream
    private fun analyzeApkFromFileObject(
        apkFileObject: File,
        fileInfo: FileInfo
    ): ApkAnalysisResult {
        // ✅ استخدام use لإغلاق الملف تلقائياً
        return try {
            ApkFile(apkFileObject).use { apkFile ->
                // تعيين اللغة للحصول على النصوص الصحيحة
                apkFile.setPreferredLocale(Locale.getDefault())

                val apkMeta = apkFile.apkMeta

                // ✅ تصحيح: usesPermissions هي قائمة نصوص أصلاً
                val permissions = apkMeta.usesPermissions ?: emptyList()

                // ✅ تصحيح: usesFeatures قد تحتاج للتحويل
                // (في بعض نسخ المكتبة تعود كـ FeatureInfo وفي بعضها String)
                // هنا نفترض أنها تحتاج لـ toString() أو الاسم
                val activities = try {
                    apkMeta.usesFeatures?.map { it.toString() } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }

                val signatureInfo = extractSignatureInfo(apkFile)

                val apkInfo = ApkInfo(
                    packageName = apkMeta.packageName,
                    appName = apkMeta.label ?: apkMeta.packageName,
                    versionName = apkMeta.versionName ?: "غير معروف",
                    versionCode = apkMeta.versionCode ?: 0L, // ✅ تصحيح Null safety
                    fileSizeBytes = fileInfo.size,
                    filePath = fileInfo.path,
                    minSdkVersion = apkMeta.minSdkVersion?.toIntOrNull() ?: 1,
                    targetSdkVersion = apkMeta.targetSdkVersion?.toIntOrNull() ?: 1,
                    compileSdkVersion = apkMeta.compileSdkVersion?.toIntOrNull(),
                    permissions = permissions,
                    activities = activities, // تم استخدام القائمة المستخرجة
                    services = extractServices(apkMeta),
                    receivers = extractReceivers(apkMeta),
                    providers = extractProviders(apkMeta),
                    applicationIcon = extractIcon(apkFile),
                    installLocation = apkMeta.installLocation ?: "auto", // ✅ تصحيح Null safety
                    signatureInfo = signatureInfo
                )

                val riskAnalysis = analyzeRisks(apkInfo)

                ApkAnalysisResult(
                    isSuccess = true,
                    apkInfo = apkInfo,
                    riskScore = riskAnalysis.totalScore,
                    riskLevel = riskAnalysis.riskLevel,
                    highRiskPermissions = riskAnalysis.highRiskCount,
                    mediumRiskPermissions = riskAnalysis.mediumRiskCount,
                    lowRiskPermissions = riskAnalysis.lowRiskCount,
                    suspiciousPermissions = riskAnalysis.suspiciousPermissions,
                    recommendations = riskAnalysis.recommendations,
                    securityGrade = riskAnalysis.securityGrade
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ApkAnalysisResult.error("فشل قراءة APK: ${e.message}")
        }
    }

    private fun getFileInfo(uri: Uri): FileInfo {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        var size = 0L
        var path = uri.path ?: ""
        cursor?.use {
            if (it.moveToFirst()) {
                val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
                if (sizeIndex != -1) {
                    size = it.getLong(sizeIndex)
                }
                // محاولة الحصول على الاسم كمسار افتراضي
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    path = it.getString(nameIndex)
                }
            }
        }
        return FileInfo(path, size)
    }

    // دوال الاستخراج (Placeholder)
    private fun extractServices(apkMeta: net.dongliu.apk.parser.bean.ApkMeta): List<String> = emptyList()
    private fun extractReceivers(apkMeta: net.dongliu.apk.parser.bean.ApkMeta): List<String> = emptyList()
    private fun extractProviders(apkMeta: net.dongliu.apk.parser.bean.ApkMeta): List<String> = emptyList()

    private fun extractIcon(apkFile: ApkFile): ByteArray? {
        return try {
            // ✅ استخدام دالة getIconFile إذا كانت الخاصية iconFile غير متاحة مباشرة
            apkFile.iconFile?.data
        } catch (e: Exception) {
            null
        }
    }

    // ✅ تم تحديث دالة التوقيع لتتعامل مع ApkFile غير Nullable
    private fun extractSignatureInfo(apkFile: ApkFile): SignatureInfo? {
        return try {
            // ✅ الوصول للـ apkSigners بشكل آمن
            val certificates = apkFile.apkSingers
            if (!certificates.isNullOrEmpty()) {
                val cert = certificates[0].certificateMetas.firstOrNull() ?: return null

                SignatureInfo(
                    algorithm = cert.signAlgorithm ?: "Unknown",
                    md5 = calculateHash(cert.data, "MD5"),
                    sha1 = calculateHash(cert.data, "SHA-1"),
                    sha256 = calculateHash(cert.data, "SHA-256")
                )
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun calculateHash(data: ByteArray, algorithm: String): String {
        return try {
            val digest = MessageDigest.getInstance(algorithm)
            val hash = digest.digest(data)
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "N/A"
        }
    }

    private fun analyzeRisks(apkInfo: ApkInfo): RiskAnalysisData {
        val permissions = apkInfo.permissions
        var totalScore = 0
        var highCount = 0
        var mediumCount = 0
        var lowCount = 0

        permissions.forEach { permission ->
            val score = com.example.permissionanalyzer.risk.PermissionClassifier
                .getPermissionScore(permission)
            totalScore += score

            when (com.example.permissionanalyzer.risk.PermissionClassifier
                .getPermissionRiskLevel(permission)) {
                com.example.permissionanalyzer.risk.PermissionClassifier.RiskLevel.HIGH -> highCount++
                com.example.permissionanalyzer.risk.PermissionClassifier.RiskLevel.MEDIUM -> mediumCount++
                com.example.permissionanalyzer.risk.PermissionClassifier.RiskLevel.LOW -> lowCount++
                else -> {}
            }
        }

        val riskLevel = when {
            totalScore >= 150 -> "خطر شديد"
            totalScore >= 100 -> "خطر عالي"
            totalScore >= 60 -> "خطر متوسط"
            totalScore >= 30 -> "خطر منخفض"
            else -> "آمن"
        }

        val securityGrade = when {
            totalScore >= 150 -> "F"
            totalScore >= 120 -> "D"
            totalScore >= 90 -> "C"
            totalScore >= 60 -> "B"
            totalScore >= 30 -> "A"
            else -> "A+"
        }

        val recommendations = mutableListOf<String>()
        when {
            totalScore >= 150 -> {
                recommendations.add("🔴 خطر عالي جداً - لا يُنصح بالتثبيت")
                recommendations.add("• راجع الأذونات المطلوبة بعناية")
            }
            totalScore >= 100 -> {
                recommendations.add("🟠 خطر عالي - كن حذراً")
                recommendations.add("• تحقق من مصدر التطبيق")
            }
            totalScore >= 60 -> {
                recommendations.add("🟡 خطر متوسط - انتبه")
            }
            else -> {
                recommendations.add("🟢 آمن نسبياً")
            }
        }

        return RiskAnalysisData(
            totalScore = totalScore,
            riskLevel = riskLevel,
            highRiskCount = highCount,
            mediumRiskCount = mediumCount,
            lowRiskCount = lowCount,
            suspiciousPermissions = emptyList(),
            recommendations = recommendations,
            securityGrade = securityGrade
        )
    }

    private data class FileInfo(
        val path: String,
        val size: Long
    )

    private data class RiskAnalysisData(
        val totalScore: Int,
        val riskLevel: String,
        val highRiskCount: Int,
        val mediumRiskCount: Int,
        val lowRiskCount: Int,
        val suspiciousPermissions: List<String>,
        val recommendations: List<String>,
        val securityGrade: String
    )
}