import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

/**
 * Release imzo (Play App Signing uchun UPLOAD key). Fayl repo'ga kirmaydi.
 * Qidirish tartibi: -PanimalsoundKeystoreProperties=<yo'l> | androidApp/keystore.properties |
 * ~/.android-keystores/animalsound/keystore.properties. Namuna: keystore.properties.example.
 */
val keystorePropertiesFile: File? = listOfNotNull(
    providers.gradleProperty("animalsoundKeystoreProperties").orNull?.let(::file),
    file("keystore.properties"),
    File(System.getProperty("user.home"), ".android-keystores/animalsound/keystore.properties"),
).firstOrNull { it.isFile }
val keystoreProperties: Properties? = keystorePropertiesFile?.let { f ->
    Properties().apply { f.inputStream().use(::load) }
}
if (keystoreProperties == null) {
    logger.warn(
        "WARNING: keystore.properties topilmadi — release build IMZOSIZ yig'iladi (Play'ga yuklab bo'lmaydi). " +
            "Qarang: androidApp/keystore.properties.example, docs/RELEASE_ANDROID.md",
    )
}

android {
    namespace = "uz.kidsbase.animalsound"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "uz.kidsbase.animalsound"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }
    signingConfigs {
        if (keystoreProperties != null) {
            create("release") {
                val storePath = keystoreProperties.getProperty("storeFile")
                    ?: error("keystore.properties: storeFile yo'q")
                // Nisbiy yo'l keystore.properties joylashgan papkaga nisbatan.
                storeFile = File(storePath).let { if (it.isAbsolute) it else File(keystorePropertiesFile!!.parentFile, storePath) }
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}
