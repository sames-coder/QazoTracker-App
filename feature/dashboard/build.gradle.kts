plugins {
    alias(libs.plugins.qazotracker.android.feature)
}

android {
    namespace = "dev.samandar.feature.dashboard"
}


dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(libs.google.play.services.auth)
    implementation(libs.androidx.room.ktx)
    implementation(libs.coil.compose)


    implementation("dev.chrisbanes.haze:haze:1.1.0")
    implementation("dev.chrisbanes.haze:haze-materials:1.1.0")
}
