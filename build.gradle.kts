// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.ksp) apply false // Utilisez l'alias KSP
    alias(libs.plugins.dagger.hilt) apply false
}