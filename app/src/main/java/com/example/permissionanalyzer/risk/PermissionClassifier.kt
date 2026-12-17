package com.example.permissionanalyzer.risk

/**
 * تصنيف شامل للأذونات حسب مستوى الخطورة
 * محدّث بناءً على أحدث المعايير الأمنية 2025
 */
object PermissionClassifier {

    /**
     * أذونات عالية الخطورة - HIGH RISK
     * النقاط: 10 لكل إذن
     */
    val HIGH_RISK_PERMISSIONS = setOf(
        // الكاميرا والميكروفون
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",

        // الموقع الدقيق
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",

        // الرسائل والمكالمات
        "android.permission.READ_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.READ_MMS",
        "android.permission.RECEIVE_MMS",
        "android.permission.CALL_PHONE",
        "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG",
        "android.permission.PROCESS_OUTGOING_CALLS",
        "android.permission.ANSWER_PHONE_CALLS",

        // جهات الاتصال
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.GET_ACCOUNTS",

        // التخزين والوسائط
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
        "android.permission.MANAGE_EXTERNAL_STORAGE",

        // البيانات الحساسة
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR",
        "android.permission.BODY_SENSORS",
        "android.permission.ACTIVITY_RECOGNITION",

        // أذونات خطرة إضافية
        "android.permission.READ_PHONE_STATE",
        "android.permission.READ_PHONE_NUMBERS",
        "android.permission.USE_SIP",
        "android.permission.ADD_VOICEMAIL",

        // أذونات الجذر والنظام (خطيرة جداً)
        "android.permission.INSTALL_PACKAGES",
        "android.permission.DELETE_PACKAGES",
        "android.permission.WRITE_SECURE_SETTINGS"
    )

    /**
     * أذونات متوسطة الخطورة - MEDIUM RISK
     * النقاط: 5 لكل إذن
     */
    val MEDIUM_RISK_PERMISSIONS = setOf(
        // الموقع التقريبي
        "android.permission.ACCESS_COARSE_LOCATION",

        // الإنترنت والشبكة
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
        "android.permission.ACCESS_WIFI_STATE",
        "android.permission.CHANGE_WIFI_STATE",
        "android.permission.CHANGE_NETWORK_STATE",

        // البلوتوث
        "android.permission.BLUETOOTH",
        "android.permission.BLUETOOTH_ADMIN",
        "android.permission.BLUETOOTH_CONNECT",
        "android.permission.BLUETOOTH_SCAN",
        "android.permission.BLUETOOTH_ADVERTISE",

        // تعديل إعدادات النظام
        "android.permission.WRITE_SETTINGS",
        "android.permission.MODIFY_AUDIO_SETTINGS",
        "android.permission.EXPAND_STATUS_BAR",

        // النوافذ المنبثقة (خطر التصيّد)
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.SYSTEM_OVERLAY_WINDOW",

        // الإشعارات
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",

        // الخدمات في الخلفية
        "android.permission.FOREGROUND_SERVICE",
        "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
        "android.permission.WAKE_LOCK",

        // الوصول لتطبيقات أخرى
        "android.permission.QUERY_ALL_PACKAGES",
        "android.permission.REQUEST_INSTALL_PACKAGES",
        "android.permission.REQUEST_DELETE_PACKAGES",

        // NFC
        "android.permission.NFC",

        // الكاميرا الخلفية (أقل خطورة)
        "android.permission.FLASHLIGHT",

        // أذونات الوسائط
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_MEDIA_VIDEO",
        "android.permission.READ_MEDIA_AUDIO",

        // أذونات إضافية
        "android.permission.RECEIVE_BOOT_COMPLETED",
        "android.permission.REORDER_TASKS",
        "android.permission.KILL_BACKGROUND_PROCESSES"
    )

    /**
     * أذونات منخفضة الخطورة - LOW RISK
     * النقاط: 1 لكل إذن
     */
    val LOW_RISK_PERMISSIONS = setOf(
        // الاهتزاز والإضاءة
        "android.permission.VIBRATE",
        "android.permission.FLASHLIGHT",

        // الخلفيات والثيمات
        "android.permission.SET_WALLPAPER",
        "android.permission.SET_WALLPAPER_HINTS",

        // حالة الشاشة
        "android.permission.WAKE_LOCK",

        // الوصول لحالة الجهاز
        "android.permission.ACCESS_NOTIFICATION_POLICY",

        // أذونات عامة
        "android.permission.DISABLE_KEYGUARD",
        "android.permission.GET_PACKAGE_SIZE",
        "android.permission.CHANGE_CONFIGURATION",

        // أذونات بسيطة
        "android.permission.EXPAND_STATUS_BAR",
        "android.permission.PERSISTENT_ACTIVITY",
        "android.permission.SET_TIME_ZONE",
        "android.permission.SET_ALARM"
    )

    /**
     * الحصول على مستوى خطورة الإذن
     */
    fun getPermissionRiskLevel(permission: String): RiskLevel {
        return when {
            HIGH_RISK_PERMISSIONS.contains(permission) -> RiskLevel.HIGH
            MEDIUM_RISK_PERMISSIONS.contains(permission) -> RiskLevel.MEDIUM
            LOW_RISK_PERMISSIONS.contains(permission) -> RiskLevel.LOW
            else -> RiskLevel.UNKNOWN
        }
    }

    /**
     * الحصول على نقاط الخطورة للإذن
     */
    fun getPermissionScore(permission: String): Int {
        return when (getPermissionRiskLevel(permission)) {
            RiskLevel.HIGH -> 10
            RiskLevel.MEDIUM -> 5
            RiskLevel.LOW -> 1
            RiskLevel.UNKNOWN -> 2 // نقاط افتراضية للأذونات غير المعروفة
        }
    }

    /**
     * الحصول على وصف مخاطر الإذن
     */
    fun getPermissionRiskDescription(permission: String): String {
        return when {
            permission in HIGH_RISK_PERMISSIONS -> {
                when {
                    "CAMERA" in permission -> "الوصول للكاميرا - يمكن التقاط صور وفيديو دون علمك"
                    "RECORD_AUDIO" in permission || "MICROPHONE" in permission ->
                        "تسجيل الصوت - يمكن التنصت على المحادثات"
                    "LOCATION" in permission -> "الوصول للموقع - تتبع تحركاتك بدقة"
                    "SMS" in permission || "MMS" in permission ->
                        "قراءة/إرسال الرسائل - الوصول لمحادثاتك الخاصة"
                    "CALL" in permission -> "إجراء المكالمات - يمكن الاتصال بأرقام مدفوعة"
                    "CONTACTS" in permission -> "الوصول لجهات الاتصال - قراءة معلومات أصدقائك"
                    "STORAGE" in permission -> "الوصول للملفات - قراءة جميع ملفاتك الشخصية"
                    "CALENDAR" in permission -> "الوصول للمواعيد - معرفة جدولك اليومي"
                    "INSTALL" in permission || "DELETE" in permission ->
                        "تثبيت/حذف التطبيقات - تحكم كامل في البرامج"
                    else -> "إذن عالي الخطورة - يؤثر على خصوصيتك"
                }
            }
            permission in MEDIUM_RISK_PERMISSIONS -> {
                when {
                    "INTERNET" in permission -> "الاتصال بالإنترنت - قد يُرسل بياناتك للخارج"
                    "BLUETOOTH" in permission -> "استخدام البلوتوث - قد يتصل بأجهزة أخرى"
                    "SYSTEM_ALERT" in permission || "OVERLAY" in permission ->
                        "عرض نوافذ فوق التطبيقات - خطر التصيّد"
                    "NOTIFICATION" in permission -> "الوصول للإشعارات - قراءة رسائلك"
                    "WAKE_LOCK" in permission -> "منع النوم - استنزاف البطارية"
                    else -> "إذن متوسط الخطورة - يحتاج للمراقبة"
                }
            }
            permission in LOW_RISK_PERMISSIONS -> "إذن منخفض الخطورة - آمن نسبياً"
            else -> "إذن غير معروف - يحتاج للفحص"
        }
    }

    enum class RiskLevel {
        HIGH, MEDIUM, LOW, UNKNOWN
    }
}