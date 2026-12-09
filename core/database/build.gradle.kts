plugins {
    alias(libs.plugins.qazotracker.android.library)
    alias(libs.plugins.qazotracker.android.hilt)
    alias(libs.plugins.qazotracker.android.room)
}

android {
    namespace = "dev.samandar.core.database"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.google.gson)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
