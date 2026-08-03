# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Preserve real file/line info in release crash stack traces instead of obfuscated noise.
-keepattributes SourceFile,LineNumberTable

# WorkManager instantiates Worker classes by reflection using the class name — the
# androidx.work consumer rules generally cover this already, but this is cheap, correct
# insurance for the one reflection-based spot in this codebase.
-keep class com.lazycoder.expensemonitor.notifications.EmiReminderWorker {
    <init>(...);
}

# kotlinx.serialization's own consumer rules normally cover its generated $$serializer
# classes already (1.7.3 ships them), but making this explicit removes one variable.
-keepattributes Signature,InnerClasses,*Annotation*
-keepclassmembers class com.lazycoder.expensemonitor.data.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.lazycoder.expensemonitor.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# androidx.security:security-crypto pulls in Google Tink, which references errorprone's
# compile-time-only annotations (source retention, never invoked at runtime) — safe to
# suppress, this is a known/documented R8+Tink interaction, not specific to this app.
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.CheckReturnValue
-dontwarn com.google.errorprone.annotations.Immutable
-dontwarn com.google.errorprone.annotations.RestrictedApi