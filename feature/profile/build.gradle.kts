plugins {
    alias(libs.plugins.pek.android.feature)
}

android {
    namespace = "az.pekstudios.pekseries.feature.profile"
}

dependencies {
    implementation(projects.core.domain)

    implementation(libs.androidx.activity.compose)

    testImplementation(projects.core.testing)
}
