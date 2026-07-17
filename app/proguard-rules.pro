# Keep Room entities
-keep class com.cycleflow.data.model.** { *; }
-keep class com.cycleflow.data.db.** { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep Compose
-dontwarn androidx.compose.**
