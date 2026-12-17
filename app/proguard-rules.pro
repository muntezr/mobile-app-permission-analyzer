# Permission Analyzer - ProGuard Rules

# ======================================
# General Android Rules
# ======================================
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes Exceptions

# Keep native methods
-keepclassmembers class * {
    native <methods>;
}

# ======================================
# AndroidX Rules
# ======================================
-keep class androidx.** { *; }
-dontwarn androidx.**

# ViewModel
-keep class * extends androidx.lifecycle.ViewModel {
    <init>();
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}

# LiveData
-keep class androidx.lifecycle.LiveData { *; }
-keep class androidx.lifecycle.MutableLiveData { *; }

# ======================================
# Kotlin Coroutines
# ======================================
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ======================================
# Material Design Components
# ======================================
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# ======================================
# Navigation Component
# ======================================
-keep class androidx.navigation.** { *; }
-keepnames class androidx.navigation.fragment.NavHostFragment

# ======================================
# ViewBinding
# ======================================
-keep class * implements androidx.viewbinding.ViewBinding {
    public static *** bind(android.view.View);
    public static *** inflate(android.view.LayoutInflater);
}

# ======================================
# Data Classes
# ======================================
-keep class com.example.permissionanalyzer.model.** { *; }
-keepclassmembers class com.example.permissionanalyzer.model.** {
    *;
}

# Keep Enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ======================================
# ViewModels
# ======================================
-keep class com.example.permissionanalyzer.viewmodel.** { *; }

# ======================================
# Optimization Settings
# ======================================
# Enable optimization
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification
-dontpreverify

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# ======================================
# Debugging (Remove in production)
# ======================================
# Uncomment to keep line numbers for debugging
# -keepattributes SourceFile,LineNumberTable
# -renamesourcefileattribute SourceFile

# ======================================
# Crashlytics / Firebase (if used)
# ======================================
# -keepattributes *Annotation*
# -keep class com.google.firebase.** { *; }
# -dontwarn com.google.firebase.**

# ======================================
# App-Specific Rules
# ======================================
# Keep PackageManager related classes
-keep class android.content.pm.** { *; }
-keep class android.content.pm.PackageManager { *; }
-keep class android.content.pm.ApplicationInfo { *; }
-keep class android.content.pm.PackageInfo { *; }

# Keep Permission-related classes
-keep class android.permission.** { *; }

# ======================================
# R8 Full Mode Compatibility
# ======================================
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# ======================================
# End of ProGuard Rules
# ======================================