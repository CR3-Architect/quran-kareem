# Minimal R8 full-mode keep rules — avoid broad wildcard keeps.

# Strip verbose/debug Android logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# Preserve kotlinx.serialization generated serializers used by CDN manifest & packs
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class com.yourapp.qurankareem.core.network.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Google Tink (API 24+ Ed25519 signature verification)
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

# Preserve Room 3.0 generated DB implementations
-keep class * extends androidx.room3.RoomDatabase {
    <init>();
}
