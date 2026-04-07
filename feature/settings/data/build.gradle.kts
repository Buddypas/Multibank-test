plugins {
    id("multibank-android-library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "me.inflowsolutions.multibank.settings.data"
//    buildFeatures {
//        buildConfig = true
//    }
}

dependencies {
    implementation(projects.core.preferences.domain)
    implementation(projects.feature.settings.domain)
    implementation(projects.core.kotlin)

    implementation(libs.androidx.core.ktx)
    implementation(libs.hilt.android)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.hilt.compiler)
}
