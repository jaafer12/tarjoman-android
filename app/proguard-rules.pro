-keep class com.jaafersabah.tarjomaniran.** { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keep,includedescriptorclasses class com.jaafersabah.tarjomaniran.**$$serializer { *; }
-keepclassmembers class com.jaafersabah.tarjomaniran.** {
    *** Companion;
}
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**
