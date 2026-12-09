import com.android.build.api.dsl.CommonExtension
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    id("dev.detekt")
    id("org.jlleitschuh.gradle.ktlint")
}

extensions.configure<CommonExtension> {
    lint.apply {
        abortOnError = true
        htmlReport = true
        xmlReport = true
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.layout.projectDirectory.file("config/detekt/detekt.yml"))
    basePath.set(rootProject.layout.projectDirectory)
    source.from("src/androidTest/java", "src/androidTest/kotlin")
}

ktlint {
    android.set(true)
    filter {
        exclude("**/generated/**")
    }
    reporters {
        reporter(ReporterType.PLAIN)
        reporter(ReporterType.CHECKSTYLE)
    }
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs Android Lint, Detekt, and Ktlint checks for this module."
    dependsOn("lintStagingDebug", "detekt", "ktlintCheck")
}
