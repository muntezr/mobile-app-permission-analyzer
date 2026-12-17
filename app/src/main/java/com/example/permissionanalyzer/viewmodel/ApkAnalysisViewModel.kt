package com.example.permissionanalyzer.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.permissionanalyzer.apk.ApkAnalyzer
import com.example.permissionanalyzer.apk.ApkAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * ViewModel لتحليل ملفات APK
 */
class ApkAnalysisViewModel(app: Application) : AndroidViewModel(app) {

    private val apkAnalyzer = ApkAnalyzer(app)

    // ✅ التعديل هنا: إضافة ؟ لنجعل النوع Nullable
    private val _analysisResult = MutableLiveData<ApkAnalysisResult?>()
    val analysisResult: LiveData<ApkAnalysisResult?> = _analysisResult

    private val _isAnalyzing = MutableLiveData<Boolean>()
    val isAnalyzing: LiveData<Boolean> = _isAnalyzing

    private val _progress = MutableLiveData<Int>()
    val progress: LiveData<Int> = _progress

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    /**
     * تحليل ملف APK من Uri
     */
    fun analyzeApk(uri: Uri) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _progress.value = 0
            _error.value = null

            try {
                // مرحلة 1: فتح الملف
                _progress.value = 20

                // مرحلة 2: قراءة البيانات
                _progress.value = 40

                // التحليل الفعلي
                val result = withContext(Dispatchers.IO) {
                    apkAnalyzer.analyzeApk(uri)
                }

                // مرحلة 3: تحليل المخاطر
                _progress.value = 80

                // مرحلة 4: اكتمال
                _progress.value = 100
                _analysisResult.value = result

                if (!result.isSuccess) {
                    _error.value = result.errorMessage
                }

            } catch (e: Exception) {
                _error.value = "خطأ غير متوقع: ${e.message}"
                // تأكد أن ApkAnalysisResult.error يُرجع كائناً وليس null
                _analysisResult.value = ApkAnalysisResult.error(e.message ?: "خطأ غير معروف")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    /**
     * تحليل ملف APK من File
     */
    fun analyzeApk(file: File) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _progress.value = 0
            _error.value = null

            try {
                _progress.value = 20

                val result = withContext(Dispatchers.IO) {
                    apkAnalyzer.analyzeApk(file)
                }

                _progress.value = 100
                _analysisResult.value = result

                if (!result.isSuccess) {
                    _error.value = result.errorMessage
                }

            } catch (e: Exception) {
                _error.value = "خطأ غير متوقع: ${e.message}"
                _analysisResult.value = ApkAnalysisResult.error(e.message ?: "خطأ غير معروف")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    /**
     * إعادة تعيين الحالة
     */
    fun reset() {
        _analysisResult.value = null // ✅ الآن هذا السطر سيعمل بنجاح
        _isAnalyzing.value = false
        _progress.value = 0
        _error.value = null
    }

    /**
     * مسح رسالة الخطأ
     */
    fun clearError() {
        _error.value = null
    }
}