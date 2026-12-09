import org.gradle.api.artifacts.VersionCatalogsExtension

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("testImplementation", catalog.findLibrary("junit").get())
}
