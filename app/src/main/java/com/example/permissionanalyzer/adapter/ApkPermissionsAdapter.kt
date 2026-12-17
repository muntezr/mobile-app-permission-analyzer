package com.example.permissionanalyzer.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.permissionanalyzer.databinding.ItemApkPermissionBinding
import com.example.permissionanalyzer.risk.PermissionClassifier

/**
 * Adapter لعرض أذونات ملف APK
 */
class ApkPermissionsAdapter : ListAdapter<String, ApkPermissionsAdapter.PermissionViewHolder>(
    PermissionDiffCallback()
) {

    inner class PermissionViewHolder(
        private val binding: ItemApkPermissionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(permission: String) {
            val permissionName = permission.substringAfterLast(".")
            val riskLevel = PermissionClassifier.getPermissionRiskLevel(permission)
            val description = PermissionClassifier.getPermissionRiskDescription(permission)

            binding.apply {
                permissionNameText.text = permissionName
                permissionFullNameText.text = permission
                permissionDescriptionText.text = description

                // تعيين اللون والأيقونة حسب مستوى الخطر
                val (icon, color) = when (riskLevel) {
                    PermissionClassifier.RiskLevel.HIGH -> {
                        "🔴" to android.R.color.holo_red_dark
                    }
                    PermissionClassifier.RiskLevel.MEDIUM -> {
                        "🟠" to android.R.color.holo_orange_dark
                    }
                    PermissionClassifier.RiskLevel.LOW -> {
                        "🟢" to android.R.color.holo_green_dark
                    }
                    PermissionClassifier.RiskLevel.UNKNOWN -> {
                        "❓" to android.R.color.darker_gray
                    }
                }

                riskIconText.text = icon
                riskLevelText.text = riskLevel.name

                val colorInt = ContextCompat.getColor(root.context, color)
                riskLevelText.setTextColor(colorInt)
                riskBadge.setBackgroundColor(colorInt)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PermissionViewHolder {
        val binding = ItemApkPermissionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PermissionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PermissionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * DiffUtil Callback
     */
    private class PermissionDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }
}