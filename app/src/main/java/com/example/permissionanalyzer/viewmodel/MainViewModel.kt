package com.example.permissionanalyzer.viewmodel

import android.app.Application
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.permissionanalyzer.model.AppInfo
import com.example.permissionanalyzer.model.RiskLevel
import com.example.permissionanalyzer.risk.PermissionRiskEvaluator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val _appsLiveData = MutableLiveData<List<AppInfo>>()
    val appsLiveData: LiveData<List<AppInfo>> = _appsLiveData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _scanProgress = MutableLiveData<ScanProgress?>()
    val scanProgress: LiveData<ScanProgress?> = _scanProgress

    private val _lastScanTime = MutableLiveData<Long?>()
    val lastScanTime: LiveData<Long?> = _lastScanTime

    // Cache للتطبيقات - لتجنب إعادة الفحص
    private var cachedApps: List<AppInfo>? = null

    /**
     * تحميل التطبيقات المثبتة بشكل غير متزامن
     * @param forceRefresh إجبار إعادة الفحص حتى لو كان هناك cache
     */
    fun loadInstalledApps(forceRefresh: Boolean = false) {
        if (!forceRefresh) {
            cachedApps?.let {
                _appsLiveData.value = it
                return
            }
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _scanProgress.value = null

            try {
                val apps = withContext(Dispatchers.IO) {
                    fetchInstalledApps()
                }

                cachedApps = apps
                _appsLiveData.value = apps
                _lastScanTime.value = System.currentTimeMillis()
            } catch (e: Exception) {
                _error.value = "حدث خطأ أثناء فحص التطبيقات: ${e.message}"
            } finally {
                _isLoading.value = false
                _scanProgress.value = null
            }
        }
    }

    /**
     * جلب التطبيقات المثبتة - يعمل على background thread
     */
    private suspend fun fetchInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = getApplication<Application>().packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val totalApps = apps.size

        apps.mapIndexedNotNull { index, app ->
            try {
                val pkg = app.packageName

                // تجاهل تطبيقات النظام إذا أردت
                // if ((app.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null

                val info = pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
                val permissions = info.requestedPermissions?.toList() ?: emptyList()

                // حساب مستوى الخطر باستخدام المقيّم الموحّد
                val riskAnalysis = PermissionRiskEvaluator.evaluateAppRisk(permissions)

                AppInfo(
                    appName = pm.getApplicationLabel(app).toString(),
                    packageName = pkg,
                    riskLevel = riskAnalysis.riskLevel,
                    permissions = permissions,
                    dangerousPermissionsCount = riskAnalysis.permissions.dangerousCount,
                    normalPermissionsCount = riskAnalysis.permissions.lowRiskCount,
                    isSystemApp = (app.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                )
            } catch (e: Exception) {
                null // تجاهل التطبيقات التي تسبب مشاكل
            } finally {
                val current = index + 1
                _scanProgress.postValue(
                    ScanProgress(
                        current = current,
                        total = totalApps,
                        currentAppName = app.loadLabel(pm).toString()
                    )
                )
            }
        }.sortedByDescending { it.riskLevel.value } // ترتيب حسب الخطورة
    }

    /**
     * فلترة التطبيقات حسب مستوى الخطر
     */
    fun filterByRiskLevel(riskLevel: RiskLevel) {
        cachedApps?.let { apps ->
            _appsLiveData.value = apps.filter { it.riskLevel == riskLevel }
        }
    }

    /**
     * إعادة تعيين الفلتر
     */
    fun resetFilter() {
        cachedApps?.let { _appsLiveData.value = it }
    }

    fun filterSystemApps() {
        cachedApps?.let { apps ->
            _appsLiveData.value = apps.filter { it.isSystemApp }
        }
    }

    /**
     * البحث في التطبيقات
     */
    fun searchApps(query: String) {
        if (query.isBlank()) {
            resetFilter()
            return
        }

        cachedApps?.let { apps ->
            _appsLiveData.value = apps.filter {
                it.appName.contains(query, ignoreCase = true) ||
                        it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    data class ScanProgress(
        val current: Int,
        val total: Int,
        val currentAppName: String
    )

    fun getTotalAppsCount(): Int = cachedApps?.size ?: 0
}
