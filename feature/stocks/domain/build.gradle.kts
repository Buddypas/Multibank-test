plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.stocks.domain"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}