plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
}

android {
    namespace = "az.pekstudios.pekseries.core.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
}
