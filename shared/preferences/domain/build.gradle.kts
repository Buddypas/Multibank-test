plugins {
    id("multibank-android-library")
}

// TODO: Plugin
android {
    namespace = "me.inflowsolutions.multibank.preferences.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}