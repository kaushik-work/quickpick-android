# QuickPick ProGuard Rules

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }

# Keep our data models (passed across layers)
-keep class com.quickpick.app.data.** { *; }
-keep class com.quickpick.app.location.LatLng { *; }

# Keep WebView JavaScript interfaces
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }

# Kotlin serialization (future use)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Play Services Location
-keep class com.google.android.gms.location.** { *; }

# OkHttp / Retrofit (future use)
-dontwarn okhttp3.**
-dontwarn retrofit2.**
