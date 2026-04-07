plugins {
    id("multibank-android-library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "me.inflowsolutions.multibank.network"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.kotlin)

    api(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.websockets)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.logging)
    implementation(libs.timber)
    implementation(libs.hilt.android)
    
    ksp(libs.hilt.compiler)
}
