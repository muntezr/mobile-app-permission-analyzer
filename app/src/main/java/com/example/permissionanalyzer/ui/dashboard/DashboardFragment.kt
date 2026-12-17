package com.example.permissionanalyzer.ui.dashboard

import android.graphics.drawable.Animatable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.permissionanalyzer.R
import com.example.permissionanalyzer.databinding.FragmentDashboardBinding
import com.example.permissionanalyzer.model.RiskLevel
import com.example.permissionanalyzer.utils.toFormattedDate
import com.example.permissionanalyzer.viewmodel.MainViewModel
import com.google.android.material.snackbar.Snackbar

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.apply {
            // زر بدء الفحص
            startScanBtn.setOnClickListener {
                viewModel.loadInstalledApps(forceRefresh = true)
            }

            // الانتقال لقائمة التطبيقات
            viewAllAppsBtn.setOnClickListener {
                findNavController().navigate(R.id.action_dashboard_to_appList)
            }

            // عرض التطبيقات عالية الخطر
            highRiskCard.setOnClickListener {
                viewModel.filterByRiskLevel(RiskLevel.HIGH)
                findNavController().navigate(R.id.action_dashboard_to_appList)
            }

            // عرض التطبيقات متوسطة الخطر
            mediumRiskCard.setOnClickListener {
                viewModel.filterByRiskLevel(RiskLevel.MEDIUM)
                findNavController().navigate(R.id.action_dashboard_to_appList)
            }

            // عرض التطبيقات الآمنة
            safeCard.setOnClickListener {
                viewModel.filterByRiskLevel(RiskLevel.SAFE)
                findNavController().navigate(R.id.action_dashboard_to_appList)
            }

            // الانتقال لتحليل APK
            analyzeApkBtn.setOnClickListener {
                findNavController().navigate(R.id.action_dashboard_to_apkAnalysis)
            }
        }
    }

    private fun observeViewModel() {
        // مراقبة البيانات
        viewModel.appsLiveData.observe(viewLifecycleOwner) { apps ->
            updateStatistics(apps)
        }

        // مراقبة حالة التحميل
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.apply {
                progressBar.isVisible = isLoading
                startScanBtn.isEnabled = !isLoading
                statsContainer.isVisible = !isLoading && viewModel.appsLiveData.value != null
                progressCard.isVisible = isLoading
                scanCard.isVisible = !isLoading
                updateScanIcon(isLoading)
            }
        }

        viewModel.scanProgress.observe(viewLifecycleOwner) { progress ->
            progress ?: return@observe
            if (progress.total > 0) {
                val percent = (progress.current * 100 / progress.total).coerceIn(0, 100)
                binding.progressBar.setProgressCompat(percent, true)
                binding.progressText.text = "جاري الفحص... $percent%"
                binding.progressSubtext.text = "تحليل ${progress.current} من ${progress.total}"
            }
        }

        viewModel.lastScanTime.observe(viewLifecycleOwner) { time ->
            val text = if (time != null) {
                "آخر فحص: ${time.toFormattedDate()}"
            } else {
                "آخر فحص: لم يتم بعد"
            }
            binding.scanStatusText.text = text
        }

        // مراقبة الأخطاء
        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStatistics(apps: List<com.example.permissionanalyzer.model.AppInfo>) {
        binding.apply {
            totalApps.text = apps.size.toString()
            highRisk.text = apps.count { it.riskLevel == RiskLevel.HIGH }.toString()
            mediumRisk.text = apps.count { it.riskLevel == RiskLevel.MEDIUM }.toString()
            safeApps.text = apps.count { it.riskLevel == RiskLevel.SAFE }.toString()

            // حساب النسبة المئوية
            val highRiskPercentage = if (apps.isNotEmpty()) {
                (apps.count { it.riskLevel == RiskLevel.HIGH } * 100 / apps.size)
            } else 0

            securityScore.text = "${100 - highRiskPercentage}%"
        }
    }

    private fun updateScanIcon(isLoading: Boolean) {
        val iconRes = if (isLoading) {
            R.drawable.ic_shield_animated
        } else {
            R.drawable.ic_shield_search
        }
        binding.scanIcon.setImageResource(iconRes)
        val drawable = binding.scanIcon.drawable
        if (drawable is Animatable) {
            if (isLoading) drawable.start() else drawable.stop()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
