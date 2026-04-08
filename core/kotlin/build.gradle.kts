plugins {
    id("multibank-android-library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "me.inflowsolutions.multibank.kotlin"
}

dependencies {
    implementation(libs.kotlinx.serialization.json)

    ksp(libs.hilt.compiler)
    implementation(libs.hilt.android)
}