import buildlogic.BuildVariantConfig

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures.compose = true
    buildFeatures.buildConfig = true

    flavorDimensions += BuildVariantConfig.dimension
    productFlavors {
        BuildVariantConfig.flavors.forEach { flavor ->
            create(flavor) {
                dimension = BuildVariantConfig.dimension
                if (flavor != BuildVariantConfig.production) {
                    applicationIdSuffix = ".$flavor"
                    versionNameSuffix = "-$flavor"
                }
                manifestPlaceholders["handsonEnvironment"] = flavor
                buildConfigField("String", "ENVIRONMENT", "\"$flavor\"")
            }
        }
    }

    buildTypes {
        named("debug") {
            applicationIdSuffix = ".debug"
        }
        named("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
