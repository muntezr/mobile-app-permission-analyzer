package com.example.permissionanalyzer.adapter

import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.permissionanalyzer.databinding.ItemAppBinding
import com.example.permissionanalyzer.model.AppInfo
import com.example.permissionanalyzer.model.RiskLevel
import com.example.permissionanalyzer.risk.PermissionRiskEvaluator

/**
 * Adapter محسّن باستخدام ListAdapter و DiffUtil
 * يوفر أداءً أفضل عند تحديث القائمة
 */
class AppsAdapter(
    private val onItemClick: (AppInfo) -> Unit
) : ListAdapter<AppInfo, AppsAdapter.AppViewHolder>(AppDiffCallback()) {

    inner class AppViewHolder(private val binding: ItemAppBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // Cache للـ PackageManager لتحسين الأداء
        private val pm: PackageManager by lazy {
            itemView.context.packageManager
        }

        fun bind(item: AppInfo) {
            binding.apply {
                // تحميل الأيقونة بشكل lazy - فقط عند الحاجة
                try {
                    appIcon.setImageDrawable(pm.getApplicationIcon(item.packageName))
                } catch (e: Exception) {
                    appIcon.setImageResource(android.R.drawable.sym_def_app_icon)
                }

                appName.text = item.appName
                packageName.text = item.packageName

                // استخدام نفس المقيّم الموحّد لضمان التطابق مع شاشة التفاصيل
                val appRiskSummary = PermissionRiskEvaluator.evaluateAppRisk(item.permissions)

                // عرض عدد الصلاحيات الخطرة (HIGH فقط) أو العدد الكلي
                permissionsCount.text = if (appRiskSummary.permissions.dangerousCount > 0) {
                    "${appRiskSummary.permissions.dangerousCount} صلاحية خطرة"
                } else {
                    "${item.permissions.size} صلاحية"
                }

                // تعيين لون الخطر
                val color = ContextCompat.getColor(root.context, appRiskSummary.riskLevel.colorResId)
                riskBadge.setBackgroundColor(color)

                // إضافة نص مستوى الخطر
                riskLabel.text = when (appRiskSummary.riskLevel) {
                    RiskLevel.HIGH -> "عالي"
                    RiskLevel.MEDIUM -> "متوسط"
                    RiskLevel.SAFE -> "آمن"
                }
                riskLabel.setTextColor(color)

                root.setOnClickListener { onItemClick(item) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val binding = ItemAppBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AppViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * DiffUtil Callback لحساب الفروقات بكفاءة
     */
    private class AppDiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}