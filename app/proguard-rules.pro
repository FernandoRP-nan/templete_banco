# Keep metadata required by Retrofit, Hilt and Gson-based DTO parsing.
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault

# Gson DTOs used by the fake BFF.
-keep class com.example.uno.**Dto { *; }

# Retrofit service interfaces.
-keep interface com.example.uno.**Api

# Room entities and generated code access.
-keep class androidx.room.RoomDatabase_Impl
-keep class com.example.uno.**Entity { *; }

# Keep Hilt entry points and generated injectors.
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.internal.GeneratedComponent

# Preserve stack traces enough for crash reporting.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
