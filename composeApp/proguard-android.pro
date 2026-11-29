# Hafara: aturan R8 khusus Android (rilis). Tujuan utama = obfuscation kode aplikasi
# (org.spotube.spotube.**) dengan risiko kecil: pustaka pihak ketiga dibiarkan utuh.

# Pustaka pihak ketiga, antarmuka plugin (Zipline/JS) dan binding Rust (UniFFI/JNA) tetap utuh.
-keep class !org.spotube.spotube.**, ** { *; }
-keep interface !org.spotube.spotube.**, ** { *; }
-keep class org.spotube.plugin_interfaces.** { *; }
-keep class uniffi.** { *; }

# Kode aplikasi: nama kelas boleh diacak, tapi struktur yang dibaca lewat refleksi tetap.
-keepclasseswithmembernames class * { native <methods>; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers @kotlinx.serialization.Serializable class org.spotube.spotube.** {
    *** Companion;
    static *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class org.spotube.spotube.**$$serializer { *; }
-keepclasseswithmembers class org.spotube.spotube.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions

# Stack trace tetap bisa dibaca dengan mapping.txt
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-dontwarn **
