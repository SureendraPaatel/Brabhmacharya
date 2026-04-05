// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
//
//// Centralise KSP arguments for Hilt across all submodules.
//// Previously these were duplicated inside every module's kapt {} block.
//subprojects {
//    tasks.withType<com.google.devtools.ksp.gradle.KspTask>().configureEach {
//        options.put("dagger.fastInit", "enabled")
//        options.put("dagger.hilt.android.internal.disableAndroidSuperclassValidation", "true")
//    }
//}

/**
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}
 */