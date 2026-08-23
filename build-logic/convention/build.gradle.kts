plugins {
    `kotlin-dsl`
}

group = "com.qazotracker.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.kotlin.serialization.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "qazotracker.android.application"
            implementationClass = "com.qazotracker.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "qazotracker.android.library"
            implementationClass = "com.qazotracker.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "qazotracker.android.compose"
            implementationClass = "com.qazotracker.buildlogic.AndroidComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "qazotracker.android.hilt"
            implementationClass = "com.qazotracker.buildlogic.AndroidHiltConventionPlugin"
        }
        register("androidRoom") {
            id = "qazotracker.android.room"
            implementationClass = "com.qazotracker.buildlogic.AndroidRoomConventionPlugin"
        }
        register("androidSerialization") {
            id = "qazotracker.android.serialization"
            implementationClass = "com.qazotracker.buildlogic.AndroidSerializationConventionPlugin"
        }
        register("androidFeature") {
            id = "qazotracker.android.feature"
            implementationClass = "com.qazotracker.buildlogic.AndroidFeatureConventionPlugin"
        }

        register("jvmLibrary") {
            id = "qazotracker.jvm.library"
            implementationClass = "com.qazotracker.buildlogic.JvmLibraryConventionPlugin"
        }
    }
}