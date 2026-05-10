# WeatherSnap ProGuard Rules
-keep class com.weathersnap.data.remote.dto.** { *; }
-keep class com.weathersnap.domain.model.** { *; }

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# Gson
-keep class com.google.gson.** { *; }
-keepattributes *Annotation*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
