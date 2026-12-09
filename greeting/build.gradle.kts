import buildlogic.AndroidSdk
import buildlogic.CompilerConfiguration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("handson.android.library")
    id("handson.android.quality")
}

android {
    namespace = "com.duylee.handsongradle.greeting"
    compileSdk {
        version = release(AndroidSdk.compileSdk)
    }

    defaultConfig {
        minSdk = AndroidSdk.minSdk
    }

    productFlavors.configureEach {
        resValue("string", "greeting_build_environment", name)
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
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
}
