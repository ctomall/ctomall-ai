import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingDir = rootProject.file("../android/signing")
val signingPropsFile = File(signingDir, "keystore.properties")
val signingProps = Properties().apply {
    if (signingPropsFile.exists()) signingPropsFile.inputStream().use { load(it) }
}
val hasReleaseSigning = signingProps.getProperty("keystoreFile")?.let {
    File(signingDir, it).exists()
} == true
val composeMain = providers.gradleProperty("composeMain").orNull == "true"

android {
    namespace = "com.ctomall.ai.compose"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = if (composeMain) "com.ctomall.ai" else "com.ctomall.ai.compose"
        minSdk = 26
        targetSdk = 35
        versionCode = if (composeMain) 34 else 21
        versionName = if (composeMain) "0.8.1-compose" else "0.3.17-compose-preview"
        manifestPlaceholders["appLabel"] = if (composeMain) "Ctomall AI" else "Ctomall Compose 预览"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = File(signingDir, signingProps.getProperty("keystoreFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
    }

    sourceSets {
        getByName("main") {
            jniLibs.srcDir(rootProject.file("../android/jniLibs"))
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3:1.6.0-alpha01")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("dev.chrisbanes.haze:haze:2.3.0")
    implementation("dev.chrisbanes.haze:haze-blur:2.3.0")
    implementation("dev.chrisbanes.haze:haze-glass:2.3.0")
}
