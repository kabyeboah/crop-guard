-dontnote org.tensorflow.**
-keep class org.tensorflow.** { *; }

-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

-dontwarn org.bouncycastle.**

-keep class com.cropguard.ai.ml.** { *; }

# Firebase / Play Services (Crashlytics consumer rules merge from AAR; keep model downloader + functions)
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.firebase.ml.modeldownloader.** { *; }
-keep class com.google.android.gms.internal.firebase_ml.** { *; }
-dontwarn com.google.firebase.**

-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

