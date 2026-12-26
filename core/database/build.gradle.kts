plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
    alias(libs.plugins.pek.android.room)
}

android {
    namespace = "az.pekstudios.pekseries.core.database"
}

dependencies {
    implementation(projects.core.domain)

    testImplementation(projects.core.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
