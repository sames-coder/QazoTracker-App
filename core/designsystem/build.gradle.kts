plugins {
    alias(libs.plugins.qazotracker.android.library)
    alias(libs.plugins.qazotracker.android.compose)
}

android {
    namespace = "dev.samandar.core.designsystem"
}

dependencies {
    implementation(project(":core:model"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}