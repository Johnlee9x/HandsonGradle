import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("com.google.devtools.ksp")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("implementation", catalog.findLibrary("androidx-room-runtime").get())
    add("ksp", catalog.findLibrary("androidx-room-compiler").get())
    add("implementation", catalog.findLibrary("retrofit").get())
    add("implementation", catalog.findLibrary("kotlinx-coroutines-android").get())
}
