plugins {
    id("multibank-android-library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "me.inflowsolutions.multibank.stocks.data"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.feature.stocks.domain)
    implementation(projects.core.network)
    implementation(projects.core.kotlin)

    implementation(libs.androidx.core.ktx)
    implementation(libs.timber)
    implementation(libs.hilt.android)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.hilt.compiler)
}
