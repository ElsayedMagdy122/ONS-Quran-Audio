# Add project specific ProGuard / R8 rules here.

# Preserve line numbers and source file names for crash report stack traces
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------
# Kotlinx Serialization
# ------------------------------------------------------------------
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class *$Companion {
    *** serializer(...);
}

# ------------------------------------------------------------------
# Ktor & OkHttp
# ------------------------------------------------------------------
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn okhttp3.**
-dontwarn okio.**

# ------------------------------------------------------------------
# Supabase
# ------------------------------------------------------------------
-keep class io.github.jan_tennert.supabase.** { *; }
-dontwarn io.github.jan_tennert.supabase.**

# ------------------------------------------------------------------
# Room Database & SQLite
# ------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# ------------------------------------------------------------------
# Koin Dependency Injection
# ------------------------------------------------------------------
-dontwarn io.insert_koin.**

# ------------------------------------------------------------------
# Media3 / ExoPlayer
# ------------------------------------------------------------------
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.common.** { *; }
-dontwarn androidx.media3.**

# ------------------------------------------------------------------
# Coil Image Loader
# ------------------------------------------------------------------
-keep class io.coil_kt.coil3.** { *; }
-dontwarn io.coil_kt.coil3.**

# ------------------------------------------------------------------
# Kotlin Coroutines
# ------------------------------------------------------------------
-dontwarn kotlinx.coroutines.**
