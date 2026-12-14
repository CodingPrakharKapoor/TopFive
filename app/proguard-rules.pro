# Keep Room generated classes
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-dontwarn androidx.room.paging.**

# Keep data model classes (used by Room + LiveData)
-keep class com.topfive.app.data.** { *; }

# Kotlin metadata
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep our notification receiver + service (accessed by reflection from AndroidManifest)
-keep class com.topfive.app.notification.** { *; }
