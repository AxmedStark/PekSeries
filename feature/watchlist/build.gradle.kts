plugins {
    alias(libs.plugins.pek.android.feature)
}

android {
    namespace = "az.pekstudios.pekseries.feature.watchlist"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.ui)

    testImplementation(projects.core.testing)
}
