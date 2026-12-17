package com.example.permissionanalyzer.ui.apk

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.permissionanalyzer.adapter.ApkPermissionsAdapter
import com.example.permissionanalyzer.databinding.FragmentApkAnalysisBinding
import com.example.permissionanalyzer.viewmodel.ApkAnalysisViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * Fragment لتحليل ملفات APK
 */
class ApkAnalysisFragment : Fragment() {

    private var _binding: FragmentApkAnalysisBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ApkAnalysisViewModel by viewModels()
    private lateinit var permissionsAdapter: ApkPermissionsAdapter

    /**
     * File Picker Launcher
     */
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.analyzeApk(it)
        }
    }

    /**
     * Storage Permission Launcher
     */
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            openFilePicker()
        } else {
            showPermissionDeniedDialog()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentApkAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupRecyclerView()
        observeViewModel()
    }

    /**
     * إعداد الواجهة
     */
    private fun setupUI() {
        binding.apply {
            // زر اختيار الملف
            selectApkButton.setOnClickListener {
                checkPermissionAndPickFile()
            }

            // زر إعادة التحليل
            resetButton.setOnClickListener {
                resetAnalysis()
            }

            // زر مشاركة التقرير
            shareReportButton.setOnClickListener {
                shareReport()
            }

            // زر عرض التقرير الكامل
            viewFullReportButton.setOnClickListener {
                showFullReport()
            }
        }
    }

    /**
     * إعداد RecyclerView للأذونات
     */
    private fun setupRecyclerView() {
        permissionsAdapter = ApkPermissionsAdapter()

        binding.permissionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = permissionsAdapter
            setHasFixedSize(true)
        }
    }

    /**
     * مراقبة ViewModel
     */
    private fun observeViewModel() {
        // مراقبة حالة التحليل
        viewModel.isAnalyzing.observe(viewLifecycleOwner) { isAnalyzing ->
            showAnalyzing(isAnalyzing)
        }

        // مراقبة التقدم
        viewModel.progress.observe(viewLifecycleOwner) { progress ->
            binding.progressBar.progress = progress
            binding.progressText.text = "$progress%"
        }

        // مراقبة النتيجة
        viewModel.analysisResult.observe(viewLifecycleOwner) { result ->
            if (result != null && result.isSuccess) {
                displayAnalysisResult(result)
            }
        }

        // مراقبة الأخطاء
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                showError(it)
                viewModel.clearError()
            }
        }
    }

    /**
     * التحقق من الصلاحية واختيار الملف
     */
    private fun checkPermissionAndPickFile() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                // Android 13+ لا يحتاج صلاحية للقراءة عبر SAF
                openFilePicker()
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                when {
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        openFilePicker()
                    }
                    shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE) -> {
                        showPermissionRationaleDialog()
                    }
                    else -> {
                        storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }
            }
            else -> {
                openFilePicker()
            }
        }
    }

    /**
     * فتح منتقي الملفات
     */
    private fun openFilePicker() {
        try {
            filePickerLauncher.launch("application/vnd.android.package-archive")
        } catch (e: Exception) {
            showError("فشل فتح منتقي الملفات: ${e.message}")
        }
    }

    /**
     * عرض حالة التحليل
     */
    private fun showAnalyzing(isAnalyzing: Boolean) {
        binding.apply {
            emptyStateLayout.isVisible = !isAnalyzing && viewModel.analysisResult.value == null
            progressLayout.isVisible = isAnalyzing
            resultLayout.isVisible = !isAnalyzing && viewModel.analysisResult.value != null
            selectApkButton.isEnabled = !isAnalyzing
        }
    }

    /**
     * عرض نتيجة التحليل
     */
    private fun displayAnalysisResult(result: com.example.permissionanalyzer.apk.ApkAnalysisResult) {
        val apkInfo = result.apkInfo ?: return

        binding.apply {
            // معلومات أساسية
            appNameText.text = apkInfo.appName
            packageNameText.text = apkInfo.packageName
            versionText.text = "${apkInfo.versionName} (${apkInfo.versionCode})"
            fileSizeText.text = apkInfo.readableFileSize

            // معلومات البناء
            minSdkText.text = "الحد الأدنى: SDK ${apkInfo.minSdkVersion}"
            targetSdkText.text = "المستهدف: SDK ${apkInfo.targetSdkVersion}"

            // تحليل المخاطر
            totalScoreText.text = result.riskScore.toString()
            securityGradeText.text = result.securityGrade
            riskLevelText.text = "${result.riskIcon} ${result.riskLevel}"

            // اللون حسب مستوى الخطر
            val color = ContextCompat.getColor(requireContext(), result.riskColorResId)
            riskLevelCard.setCardBackgroundColor(color)
            riskLevelText.setTextColor(android.graphics.Color.WHITE)

            // Progress Bar
            riskProgressBar.progress = result.riskPercentage
            riskPercentageText.text = "${result.riskPercentage}%"

            // إحصائيات الأذونات
            totalPermissionsText.text = apkInfo.permissionsCount.toString()
            highRiskCountText.text = result.highRiskPermissions.toString()
            mediumRiskCountText.text = result.mediumRiskPermissions.toString()
            lowRiskCountText.text = result.lowRiskPermissions.toString()

            // الأذونات المشبوهة
            if (result.suspiciousPermissions.isNotEmpty()) {
                suspiciousPermissionsCard.isVisible = true
                suspiciousCountText.text = result.suspiciousPermissions.size.toString()
                suspiciousListText.text = result.suspiciousPermissions.joinToString("\n") {
                    "• ${it.substringAfterLast(".")}"
                }
            } else {
                suspiciousPermissionsCard.isVisible = false
            }

            // التوصيات
            recommendationsText.text = result.recommendations.joinToString("\n\n")

            // تغيير لون البطاقة بناءً على الخطورة
            val recColor = when {
                result.shouldNotInstall -> android.R.color.holo_red_light
                result.isDangerous -> android.R.color.holo_orange_light
                else -> android.R.color.holo_green_light
            }
            recommendationsCard.setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), recColor)
            )

            // عرض قائمة الأذونات
            permissionsAdapter.submitList(apkInfo.permissions)

            // عرض المكونات إذا وُجدت
            if (apkInfo.totalComponents > 0) {
                componentsCard.isVisible = true
                activitiesCountText.text = "الأنشطة: ${apkInfo.activities.size}"
                servicesCountText.text = "الخدمات: ${apkInfo.services.size}"
                receiversCountText.text = "المستقبلات: ${apkInfo.receivers.size}"
                providersCountText.text = "المزودات: ${apkInfo.providers.size}"
            } else {
                componentsCard.isVisible = false
            }

            // عرض معلومات التوقيع إذا وُجدت
            if (apkInfo.signatureInfo != null) {
                signatureCard.isVisible = true
                signatureAlgorithmText.text = "الخوارزمية: ${apkInfo.signatureInfo.algorithm}"
                signatureMd5Text.text = "MD5: ${apkInfo.signatureInfo.md5}"
                signatureSha1Text.text = "SHA-1: ${apkInfo.signatureInfo.sha1}"
            } else {
                signatureCard.isVisible = false
            }
        }
    }

    /**
     * إعادة تعيين التحليل
     */
    private fun resetAnalysis() {
        viewModel.reset()
        binding.apply {
            emptyStateLayout.isVisible = true
            resultLayout.isVisible = false
        }
    }

    /**
     * مشاركة التقرير
     */
    private fun shareReport() {
        val result = viewModel.analysisResult.value
        if (result != null && result.isSuccess) {
            val shareText = """
                ${result.detailedReport}
                
                ━━━━━━━━━━━━━━━━━━━━
                تم إنشاء هذا التقرير بواسطة محلل الصلاحيات
                APK Analysis Report
            """.trimIndent()

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "تقرير تحليل APK: ${result.apkInfo?.appName}"
                )
            }

            startActivity(Intent.createChooser(shareIntent, "مشاركة التقرير"))
        } else {
            showError("لا يوجد تقرير للمشاركة")
        }
    }

    /**
     * عرض التقرير الكامل
     */
    private fun showFullReport() {
        val result = viewModel.analysisResult.value
        if (result != null && result.isSuccess) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("📊 التقرير الكامل")
                .setMessage(result.detailedReport)
                .setPositiveButton("إغلاق", null)
                .setNeutralButton("مشاركة") { _, _ ->
                    shareReport()
                }
                .show()
        }
    }

    /**
     * عرض رسالة خطأ
     */
    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    /**
     * عرض dialog توضيح الصلاحية
     */
    private fun showPermissionRationaleDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("صلاحية مطلوبة")
            .setMessage("يحتاج التطبيق لصلاحية الوصول للتخزين لاختيار ملف APK وتحليله.")
            .setPositiveButton("منح الصلاحية") { _, _ ->
                storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /**
     * عرض dialog رفض الصلاحية
     */
    private fun showPermissionDeniedDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("صلاحية مرفوضة")
            .setMessage("لا يمكن اختيار ملفات APK بدون صلاحية الوصول للتخزين. هل تريد فتح الإعدادات؟")
            .setPositiveButton("فتح الإعدادات") { _, _ ->
                openAppSettings()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    /**
     * فتح إعدادات التطبيق
     */
    private fun openAppSettings() {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
            startActivity(intent)
        } catch (e: Exception) {
            showError("فشل فتح الإعدادات")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}