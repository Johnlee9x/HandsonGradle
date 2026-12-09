import buildlogic.AndroidSdk
import buildlogic.CompilerConfiguration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("handson.android.application")
    id("handson.android.hilt")
    id("handson.android.data")
    id("handson.android.unit-test")
    id("handson.android.quality")
}

android {
    namespace = "com.duylee.handsongradle"
    compileSdk {
        version = release(AndroidSdk.compileSdk)
    }

    defaultConfig {
        applicationId = "com.duylee.handsongradle"
        minSdk = AndroidSdk.minSdk
        targetSdk = AndroidSdk.targetSdk
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = CompilerConfiguration.javaVersion
        targetCompatibility = CompilerConfiguration.javaVersion
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(CompilerConfiguration.javaVersion.toString()))
        allWarningsAsErrors.set(CompilerConfiguration.kotlinWarningsAsErrors)
    }
}

dependencies {
    implementation(project(":greeting"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
