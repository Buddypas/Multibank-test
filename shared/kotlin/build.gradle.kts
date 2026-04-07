plugins {
    id("multibank-android-library")
}

android {
    namespace = "me.inflowsolutions.multibank.kotlin"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
}