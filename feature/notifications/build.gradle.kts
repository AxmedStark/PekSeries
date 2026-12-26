plugins {
    alias(libs.plugins.pek.android.feature)
}

android {
    namespace = "az.pekstudios.pekseries.feature.notifications"
}

dependencies {
    implementation(projects.core.database)
    implementation(projects.core.domain)

    testImplementation(projects.core.testing)
}
