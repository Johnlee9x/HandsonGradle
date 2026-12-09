import buildlogic.BuildVariantConfig

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures.compose = true
    buildFeatures.buildConfig = true
    buildFeatures.resValues = true

    flavorDimensions += BuildVariantConfig.dimension
    productFlavors {
        BuildVariantConfig.flavors.forEach { flavor ->
            create(flavor) {
                dimension = BuildVariantConfig.dimension
                buildConfigField("String", "ENVIRONMENT", "\"$flavor\"")
                resValue("string", "greeting_build_environment", flavor)
            }
        }
    }
}
