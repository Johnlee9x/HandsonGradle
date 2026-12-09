package buildlogic

object BuildVariantConfig {
    const val dimension = "default"
    const val staging = "staging"
    const val production = "production"
    val flavors = listOf("dev", staging, "preprod", production, "support")
}
