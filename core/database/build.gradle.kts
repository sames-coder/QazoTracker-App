plugins {
    alias(libs.plugins.qazotracker.android.library)
    alias(libs.plugins.qazotracker.android.hilt)
    alias(libs.plugins.qazotracker.android.room)
}

android {
    namespace = "dev.samandar.core.database"
}

<<<<<<< HEAD
=======


>>>>>>> 4d2397643124c39d8e8860be6ff71aafbbb4206e
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:network"))

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.google.gson)
    implementation(libs.kotlinx.coroutines.android)
<<<<<<< HEAD

    testImplementation(libs.junit)
}
=======
}



// jsncjksndkcjks
>>>>>>> 4d2397643124c39d8e8860be6ff71aafbbb4206e
