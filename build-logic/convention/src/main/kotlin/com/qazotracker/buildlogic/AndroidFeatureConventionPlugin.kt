package com.qazotracker.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("qazotracker.android.library")
        pluginManager.apply("qazotracker.android.compose")
        pluginManager.apply("qazotracker.android.hilt")

        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

        dependencies {
            // Core modullar
            add("implementation", project(":core:model"))
            add("implementation", project(":core:designsystem"))
            add("implementation", project(":core:database"))

            // Navigation
            add("implementation", libs.findLibrary("androidx-navigation-compose").get())
            add("implementation", libs.findLibrary("androidx-hilt-navigation-compose").get())

            // Core Android
            add("implementation", libs.findLibrary("androidx-core-ktx").get())

            // Coroutines
            add("implementation", libs.findLibrary("kotlinx-coroutines-android").get())

            // Test (barcha modullarda bir xil)
            add("testImplementation", libs.findLibrary("junit").get())
            add("androidTestImplementation", libs.findLibrary("androidx-junit").get())
            add("androidTestImplementation", libs.findLibrary("androidx-espresso-core").get())
        }
    }
}