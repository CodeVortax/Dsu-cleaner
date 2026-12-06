import com.android.build.api.dsl.ApplicationExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<ApplicationExtension>("android") {
    namespace = "com.dsu.cleaner"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.dsu.cleaner"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }

    // Same signing contract as Dsu Snap (env vars set by CI from repo secrets).
    val envStoreFile = System.getenv("SIGNING_KEYSTORE_FILE")
    val envStorePass = System.getenv("SIGNING_STORE_PASSWORD")
    val envKeyAlias = System.getenv("SIGNING_KEY_ALIAS")
    val envKeyPass = System.getenv("SIGNING_KEY_PASSWORD")
    val hasEnvSigning = !envStoreFile.isNullOrEmpty() && !envStorePass.isNullOrEmpty()

    if (hasEnvSigning) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(envStoreFile!!)
                storePassword = envStorePass
                keyAlias = envKeyAlias
                keyPassword = if (!envKeyPass.isNullOrEmpty()) envKeyPass else envStorePass
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (hasEnvSigning) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.08.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3:1.5.0-alpha26")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.core:core-ktx:1.19.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("com.github.topjohnwu.libsu:core:6.0.0")
}
