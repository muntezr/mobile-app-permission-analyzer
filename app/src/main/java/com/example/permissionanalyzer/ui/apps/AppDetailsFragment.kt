package com.example.permissionanalyzer.ui.apps

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.permissionanalyzer.databinding.FragmentAppDetailsBinding
import com.example.permissionanalyzer.risk.PermissionClassifier
import com.example.permissionanalyzer.risk.PermissionRiskEvaluator
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class AppDetailsFragment : Fragment() {

    private var _binding: FragmentAppDetailsBinding? = null
    private val binding get() = _binding!!

    // 🔑 launcher الصحيح لإلغاء التثبيت
    private val uninstallLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                Snackbar.make(binding.root, "تم حذف التطبيق", Snackbar.LENGTH_SHORT).show()
                findNavController().popBackStack() // العودة بعد الحذف
            }
            // إذا رفض المستخدم → لا نفعل شيئًا
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val packageName = AppDetailsFragmentArgs.fromBundle(requireArguments()).packageName
        if (packageName.isBlank()) {
            Snackbar.make(binding.root, "اسم الحزمة غير متوفر", Snackbar.LENGTH_SHORT).show()
            binding.openSettingsBtn.isEnabled = false
            binding.uninstallBtn.isEnabled = false
            return
        }

        setupListeners(packageName)
        loadAppDetails(packageName)
    }

    private fun setupListeners(packageName: String) {
        binding.openSettingsBtn.setOnClickListener {
            openAppSettings(packageName)
        }

        binding.uninstallBtn.setOnClickListener {
            uninstallApp(packageName)
        }
    }

    private fun loadAppDetails(packageName: String) {
        try {
            val pm = requireContext().packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            val packageInfo = pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)

            binding.appIcon.setImageDrawable(pm.getApplicationIcon(appInfo))
            binding.appName.text = pm.getApplicationLabel(appInfo)
            binding.appPackage.text = packageName
            binding.versionName.text = "الإصدار: ${packageInfo.versionName}"

            val installDate = packageInfo.firstInstallTime
            binding.installDateText.text =
                "تاريخ التثبيت: ${formatDate(installDate)}"

            val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
            analyzeAndDisplayPermissions(permissions)

        } catch (e: Exception) {
            Snackbar.make(binding.root, "خطأ في تحميل التفاصيل", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun analyzeAndDisplayPermissions(permissions: List<String>) {
        val dangerous = mutableListOf<String>()
        val medium = mutableListOf<String>()
        val normal = mutableListOf<String>()

        permissions.forEach { permission ->
            when (PermissionRiskEvaluator.evaluatePermission(permission)) {
                PermissionRiskEvaluator.PermissionRiskLevel.HIGH -> dangerous.add(permission)
                PermissionRiskEvaluator.PermissionRiskLevel.MEDIUM -> medium.add(permission)
                PermissionRiskEvaluator.PermissionRiskLevel.LOW -> normal.add(permission)
            }
        }

        binding.totalPermissions.text = permissions.size.toString()
        binding.dangerousCount.text = dangerous.size.toString()
        binding.mediumCount.text = medium.size.toString()
        binding.normalCount.text = normal.size.toString()

        val text = buildString {
            if (dangerous.isNotEmpty()) {
                append("🔴 صلاحيات عالية الخطورة:\n")
                dangerous.forEach { append("• ${it.substringAfterLast(".")}\n") }
                append("\n")
            }
            if (medium.isNotEmpty()) {
                append("🟠 صلاحيات متوسطة الخطورة:\n")
                medium.forEach { append("• ${it.substringAfterLast(".")}\n") }
                append("\n")
            }
            if (normal.isNotEmpty()) {
                append("🟢 صلاحيات عادية:\n")
                normal.forEach { append("• ${it.substringAfterLast(".")}\n") }
            }
        }

        binding.permissionsListText.text = text
        binding.recommendationsText.text = buildPermissionRecommendations(permissions)
    }

    private fun buildPermissionRecommendations(permissions: List<String>): String {
        if (permissions.isEmpty()) {
            return "لا توجد صلاحيات مطلوبة لهذا التطبيق. هذا مؤشر جيد على الخصوصية."
        }

        val recommendationLines = permissions
            .sortedByDescending { permissionRiskPriority(it) }
            .take(8)
            .map { permission ->
                val simpleName = permission.substringAfterLast(".")
                val riskIcon = when (PermissionRiskEvaluator.evaluatePermission(permission)) {
                    PermissionRiskEvaluator.PermissionRiskLevel.HIGH -> "🔴"
                    PermissionRiskEvaluator.PermissionRiskLevel.MEDIUM -> "🟠"
                    PermissionRiskEvaluator.PermissionRiskLevel.LOW -> "🟢"
                }
                val advice = recommendationFor(permission)
                "$riskIcon $simpleName: $advice"
            }

        val footer =
            if (permissions.size > 8) "\n\n• تم عرض أهم 8 صلاحيات فقط لسهولة القراءة."
            else ""

        return recommendationLines.joinToString("\n\n") + footer
    }

    private fun permissionRiskPriority(permission: String): Int {
        return when (PermissionRiskEvaluator.evaluatePermission(permission)) {
            PermissionRiskEvaluator.PermissionRiskLevel.HIGH -> 3
            PermissionRiskEvaluator.PermissionRiskLevel.MEDIUM -> 2
            PermissionRiskEvaluator.PermissionRiskLevel.LOW -> 1
        }
    }

    private fun recommendationFor(permission: String): String {
        val name = permission.substringAfterLast(".")
        return when {
            "CAMERA" in name -> "فعّل الإذن فقط عند التصوير وتجنب السماح الدائم."
            "RECORD_AUDIO" in name || "MICROPHONE" in name -> "تحقق من الحاجة الفعلية للتسجيل وأوقفه عند عدم الاستخدام."
            "LOCATION" in name -> "اختر السماح أثناء الاستخدام فقط وتجنب الموقع بالخلفية."
            "SMS" in name || "MMS" in name -> "راقب أي سلوك إرسال رسائل غير متوقع."
            "CALL" in name || "PHONE" in name -> "تأكد أن التطبيق موثوق قبل السماح بالمكالمات أو قراءة حالة الهاتف."
            "CONTACTS" in name || "ACCOUNTS" in name -> "لا تمنح هذا الإذن إلا لتطبيقات التواصل الضرورية."
            "STORAGE" in name || "MEDIA" in name -> "راجع الملفات التي يصل إليها التطبيق بانتظام."
            "CALENDAR" in name -> "اسمح به فقط للتطبيقات التي تعتمد على المواعيد فعلا."
            "INTERNET" in name || "NETWORK" in name -> "راقب استهلاك البيانات وتحقق من مصدر التطبيق."
            "BLUETOOTH" in name -> "عطّل البلوتوث عند عدم الحاجة لتقليل مخاطر الاتصال غير المرغوب."
            "NOTIFICATION" in name -> "لا تسمح بقراءة الإشعارات إلا للتطبيقات الموثوقة."
            "SYSTEM_ALERT" in name || "OVERLAY" in name ->
                "تجنب منحه إلا عند الضرورة لأنه قد يستخدم لواجهات تصيّد."
            "INSTALL" in name || "DELETE" in name -> "إذن شديد الحساسية؛ يفضّل رفضه إن لم يكن ضروريا."
            else -> PermissionClassifier.getPermissionRiskDescription(permission)
        }
    }

    private fun openAppSettings(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }

    private fun uninstallApp(packageName: String) {

        if (!canUninstall(packageName)) {
            Snackbar.make(binding.root, "لا يمكن حذف تطبيقات النظام", Snackbar.LENGTH_SHORT).show()
            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("تأكيد الحذف")
            .setMessage("هل تريد حذف هذا التطبيق؟")
            .setPositiveButton("موافق") { _, _ ->
                val intent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:$packageName")
                }
                uninstallLauncher.launch(intent)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }


    private fun canUninstall(packageName: String): Boolean {
        return try {
            val appInfo =
                requireContext().packageManager.getApplicationInfo(packageName, 0)

            val isSystem =
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            !isSystem
        } catch (e: Exception) {
            false
        }
    }

    private fun formatDate(timestamp: Long): String {
        return android.text.format.DateFormat
            .format("dd/MM/yyyy", timestamp)
            .toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
