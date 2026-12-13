# AnimalSound — R8 qoidalari (release: isMinifyEnabled + isShrinkResources).
# Kutubxonalarning o'z consumer qoidalari (Compose, kotlinx.serialization, Koin, Compose Resources,
# navigation) AAR ichida keladi; bu yerda faqat loyiha uchun zarur qo'shimchalar.

# Crash hisobotlari (Play Console) o'qilishi uchun qator raqamlari; mapping.txt Play'ga avtomatik yuklanadi.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- kotlinx.serialization: type-safe navigation route'lari (@Serializable) -------------------------
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-dontnote kotlinx.serialization.**
-keepclassmembers @kotlinx.serialization.Serializable class uz.kidsbase.animalsound.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class uz.kidsbase.animalsound.**$$serializer { *; }
-keepclasseswithmembers class uz.kidsbase.animalsound.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Koin: ViewModel konstruktorlari DSL orqali (reflection yo'q), lekin nomlar log/xatolarda o'qilsin ----
-keepnames class * extends androidx.lifecycle.ViewModel

# --- Compose Multiplatform Resources: generated Res accessor'lari -----------------------------------
-keep class animalsound.shared.generated.resources.** { *; }

# --- Release'da verbose/debug loglarni olib tashlash ---------------------------------------------------
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
