# Keep Kotlinx Serialization generated classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.scrabblepro.app.model.**$$serializer { *; }
-keepclassmembers class com.scrabblepro.app.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.scrabblepro.app.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
