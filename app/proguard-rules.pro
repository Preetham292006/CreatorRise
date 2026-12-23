# CreatorRise ProGuard / R8 Rules

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Retrofit 2 & OkHttp
-dontnote retrofit2.Platform
-dontwarn retrofit2.Platform$Java8
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Gson
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.code.gson.annotations.SerializedName <fields>;
}
-keep class com.example.creatorrise.data.remote.dto.** { *; }
-keep class com.example.creatorrise.data.local.entity.** { *; }

# Material Components & AndroidX
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**
-dontwarn androidx.**
