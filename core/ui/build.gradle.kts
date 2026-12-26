plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.library.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "az.pekstudios.pekseries.core.ui"
}

// The saved picture the test compares with. After a change that is meant to be
// seen: ./gradlew :core:ui:recordRoborazziDebug, then look at it in the diff.
roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/pictures"))
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.platform.ui)

    implementation(libs.androidx.compose.material.icons.extended)

    testImplementation(projects.platform.testing)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.coil.compose)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
