plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.settings.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}