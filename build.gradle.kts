// Top-level build file for the Jules Android App.
// This file defines the build configurations and plugins that are common to all modules in the project.

plugins {
    // The Android Application plugin is applied here, but deferred to the app module.
    // This is the standard way to configure a multi-module Android project.
    id("com.android.application") version "8.2.0" apply false

    // The Kotlin Android plugin provides support for the Kotlin language in Android projects.
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
}