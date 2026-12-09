package buildlogic

import org.gradle.api.JavaVersion

object CompilerConfiguration {
    val javaVersion = JavaVersion.VERSION_11
    const val kotlinWarningsAsErrors = false
}
