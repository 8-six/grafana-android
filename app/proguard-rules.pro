# kotlinx.serialization looks up serializers by reflection on generated companions.
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.github.eightsix.graft.**$$serializer { *; }
-keepclassmembers class io.github.eightsix.graft.** {
    *** Companion;
}
-keepclasseswithmembers class io.github.eightsix.graft.** {
    kotlinx.serialization.KSerializer serializer(...);
}
