# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.example.bookkeeping.**$$serializer { *; }
-keepclassmembers class com.example.bookkeeping.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.bookkeeping.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities
-keep class com.example.bookkeeping.data.local.entity.** { *; }
-keep class com.example.bookkeeping.data.local.database.** { *; }

# Keep Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Keep Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Keep OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep data classes
-keep class com.example.bookkeeping.domain.model.** { *; }
-keep class com.example.bookkeeping.data.remote.dto.** { *; }
