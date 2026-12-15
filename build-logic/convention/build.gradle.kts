plugins {
    `kotlin-dsl`
}

group = "io.github.eightsix.graft.buildlogic"

kotlin {
    jvmToolchain(21)
}

// compileOnly: the root build script loads the plugins, so each one exists once per build.
dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.compiler.gradle.plugin)
    compileOnly(libs.kotlin.allopen.gradle.plugin)
    compileOnly(libs.baselineprofile.gradle.plugin)
    compileOnly(libs.roborazzi.gradle.plugin)
    compileOnly(libs.ktlint.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "graft.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }

        register("androidLibrary") {
            id = "graft.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }

        register("androidCompose") {
            id = "graft.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }

        register("androidBenchmark") {
            id = "graft.android.benchmark"
            implementationClass = "AndroidBenchmarkConventionPlugin"
        }

        register("kotlinJvm") {
            id = "graft.kotlin.jvm"
            implementationClass = "KotlinJvmConventionPlugin"
        }


    }
}
