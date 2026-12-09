import buildlogic.AndroidSdk
import buildlogic.CompilerConfiguration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.duylee.handsongradle.greeting"
    compileSdk {
        version = release(AndroidSdk.compileSdk)
    }

    defaultConfig {
        minSdk = AndroidSdk.minSdk
    }

    compileOptions {
        sourceCompatibility = CompilerConfiguration.javaVersion
        targetCompatibility = CompilerConfiguration.javaVersion
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.fromTarget(CompilerConfiguration.javaVersion.toString()))
        allWarningsAsErrors.set(CompilerConfiguration.kotlinWarningsAsErrors)
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
}
