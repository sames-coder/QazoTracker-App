plugins {
    alias(libs.plugins.qazotracker.android.feature)
    alias(libs.plugins.qazotracker.android.serialization)
}

android {
    namespace = "dev.samandar.education"
}

dependencies{
    implementation(project(":core:network"))
}