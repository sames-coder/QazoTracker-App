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
}