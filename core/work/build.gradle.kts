plugins {
    alias(libs.plugins.qazotracker.android.library)
    alias(libs.plugins.qazotracker.android.hilt)
}

android {
    namespace = "dev.samandar.core.work"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))

    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
}