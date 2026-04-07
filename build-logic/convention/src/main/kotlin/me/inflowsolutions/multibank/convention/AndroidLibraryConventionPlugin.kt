package me.inflowsolutions.multibank.convention

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin: Plugin<Project>  {
    override fun apply(target: Project) {
        with(target) {
            applyPlugins()
            configureAndroid()
        }
    }

    private fun Project.applyPlugins() {
        with(pluginManager) {
            apply("com.android.library")
        }
    }

    private fun Project.configureAndroid() {
        extensions.configure<LibraryExtension> {
//            namespace = "me.inflowsolutions.${project.name.replace(":", ".")}"
            compileSdk {
                version = release(libs.version("android.compileSdk").toInt()) {
                    minorApiLevel = libs.version("android.compileSdk.minorApi").toInt()
                }
            }

            defaultConfig {
                minSdk = libs.version("android.minSdk").toInt()
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_11
                targetCompatibility = JavaVersion.VERSION_11
            }
        }
    }
}