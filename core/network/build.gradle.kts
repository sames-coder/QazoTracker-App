// core/network/build.gradle.kts
plugins {
    alias(libs.plugins.qazotracker.android.library)
    alias(libs.plugins.qazotracker.android.hilt)
}

android {
    namespace = "dev.samandar.core.network"
}

dependencies {
    implementation(project(":core:model"))

    api(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
}