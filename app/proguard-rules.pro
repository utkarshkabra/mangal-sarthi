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

# PDFBox (guest list import from PDFs). It finds its fonts and glyph lists by name, so keep it whole.
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-keep class com.tom_roush.harmony.** { *; }
-dontwarn com.gemalto.jp2.**
-dontwarn org.bouncycastle.**
-dontwarn javax.xml.**
