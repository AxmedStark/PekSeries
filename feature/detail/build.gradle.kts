plugins {
    alias(libs.plugins.pek.android.feature)
}

android {
    namespace = "az.pekstudios.pekseries.feature.detail"
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)

    testImplementation(projects.core.testing)
}
