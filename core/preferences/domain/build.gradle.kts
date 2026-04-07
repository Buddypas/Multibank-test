plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.preferences.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}