plugins {
    alias(libs.plugins.graft.kotlin.jvm)
}

dependencies {
    api(platform(libs.junit.bom))
    api(libs.junit.jupiter)
    api(libs.kotlinx.coroutines.test)
}
