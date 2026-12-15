# ProGuard rules for ISD Extension
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep class com.example.domain.** { *; }
-keep class com.example.data.** { *; }
-keep class com.example.BuildConfig { *; }
-dontwarn org.xmlpull.v1.**

