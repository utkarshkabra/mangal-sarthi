# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.utkarshkabra.mangalsarthi.**$$serializer { *; }
-keepclassmembers class com.utkarshkabra.mangalsarthi.** {
    *** Companion;
}
-keepclasseswithmembers class com.utkarshkabra.mangalsarthi.** {
    kotlinx.serialization.KSerializer serializer(...);
}
