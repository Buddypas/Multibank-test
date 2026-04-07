plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.mvi"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}