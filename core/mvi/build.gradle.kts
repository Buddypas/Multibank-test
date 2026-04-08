plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.mvi"
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.kotlinx.coroutines.core)
}