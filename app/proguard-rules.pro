# Keep kotlinx.serialization serializers & enum classes for local JSON persistence
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.windtrip.app.model.**$$serializer { *; }
-keepclassmembers class com.windtrip.app.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.windtrip.app.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep enum com.windtrip.app.model.** { *; }
-keep enum com.windtrip.app.ui.theme.AppThemeMode { *; }
-keep,includedescriptorclasses class com.windtrip.app.ui.theme.AppThemeMode$$serializer { *; }
