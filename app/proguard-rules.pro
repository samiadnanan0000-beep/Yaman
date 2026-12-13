# Bustan Al-Taalum Release & R8 Rules
-keep class com.example.data.local.** { *; }
-keep class com.example.model.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}
-dontwarn kotlinx.coroutines.flow.**
