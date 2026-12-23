# Keep Kotlinx Serialization generated classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.selah.bible.data.importer.**$$serializer { *; }
-keepclassmembers class com.selah.bible.data.importer.** {
    *** Companion;
}

# Keep Room entities/database
-keep class com.selah.bible.data.local.db.** { *; }
