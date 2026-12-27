import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
    alias(libs.plugins.pek.android.application)
    alias(libs.plugins.pek.android.application.compose)
    alias(libs.plugins.pek.android.hilt)
    alias(libs.plugins.pek.android.firebase)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "az.pekstudios.pekseries"
    defaultConfig.applicationId = "az.pekstudios.pekseries"
    defaultConfig.manifestPlaceholders["sendsAnalytics"] = "false"

    // With the merged manifest, so that a test can check it.
    testOptions.unitTests.isIncludeAndroidResources = true

    buildTypes {
        // Only release.yml turns this on. Any other minified build only checks or
        // measures, often with the placeholder Firebase config, and must not upload.
        matching { it.name in setOf("release", "benchmark") }.configureEach {
            configure<CrashlyticsExtension> {
                mappingFileUploadEnabled = providers
                    .gradleProperty("pek.uploadCrashMapping")
                    .map(String::toBoolean)
                    .getOrElse(false)
            }
        }
    }
}

androidComponents {
    // Only the build for Google Play. The others have the same application id, so
    // Firebase could not tell their events from the real ones.
    onVariants(selector().withName("prodRelease")) { variant ->
        variant.manifestPlaceholders.put("sendsAnalytics", "true")
    }
}

// Gradle makes this one too late for the block below.
val devDebugImplementation: Configuration by configurations.creating

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.work)

    implementation(projects.feature.auth)
    implementation(projects.feature.detail)
    implementation(projects.feature.home)
    implementation(projects.feature.notifications)
    implementation(projects.feature.profile)
    implementation(projects.feature.search)
    implementation(projects.feature.watchlist)

    implementation(projects.platform.ui)
    // Chucker and the request log. No other build may have them, see TestToolsTest.
    devDebugImplementation(projects.platform.devtools)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.firebase.crashlytics)
    // The manifest names the push service, and lint checks its parent class.
    implementation(libs.firebase.messaging)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
