// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Plugin versions resolved here are locked in buildscript-gradle.lockfile (ARCHITECTURE "Build notes", toolchain pins).
buildscript {
    configurations.classpath {
        resolutionStrategy.activateDependencyLocking()
    }
    // Patched releases of the plugin's own libraries (OSV advisories in the versions AGP requests; bundle
    // buildtool-patched in gradle/libs.versions.toml). A constraint only raises a module that is already on the
    // classpath, so nothing is added; app/build.gradle.kts applies the same versions to the lint tool and test platform.
    dependencies {
        constraints {
            libs.bundles.buildtool.patched.get().forEach { lib ->
                add("classpath", "${lib.module}:${lib.versionConstraint.requiredVersion}") {
                    because("Known advisories (OSV) in the version the Android Gradle Plugin requests")
                }
            }
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}