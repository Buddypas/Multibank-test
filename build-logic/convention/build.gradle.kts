plugins {
    `kotlin-dsl`
}

group = "me.inflowsolutions.multibank.buildlogic"

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("multibank-android-library") {
            id = "multibank-android-library"
            implementationClass = "me.inflowsolutions.multibank.convention.AndroidLibraryConventionPlugin"
        }
    }
}
