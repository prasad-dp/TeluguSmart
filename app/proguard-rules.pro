# Keep line numbers and source file names for readable Play Console crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep application, IME service, and data models
-keep class com.example.TeluguSmartApplication { *; }
-keep class com.example.ime.TeluguSmartImeService { *; }
-keep class com.example.data.** { *; }
-keep class com.example.model.** { *; }

# Moshi & Retrofit
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }

# Prevent R8 warnings from optional/transitive reflection references
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
