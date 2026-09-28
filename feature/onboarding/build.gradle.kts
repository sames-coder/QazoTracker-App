plugins {
    alias(libs.plugins.qazotracker.android.feature)
}

android {
    namespace = "dev.samandar.feature.onboarding"
}

dependencies {
    implementation(project(":feature:dashboard"))
    implementation(libs.google.play.services.auth)
}
