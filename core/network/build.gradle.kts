plugins {
    alias(libs.plugins.graft.kotlin.jvm)
}

dependencies {
    api(libs.okhttp)

    testImplementation(projects.core.testing)
    testImplementation(libs.okhttp.mockwebserver)
}
