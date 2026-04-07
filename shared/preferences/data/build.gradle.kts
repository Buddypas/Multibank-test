plugins {
    id("multibank-android-library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "me.inflowsolutions.multibank.preferences.data"
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.shared.preferences.domain)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.core.ktx)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
