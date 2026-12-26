plugins {
    alias(libs.plugins.pek.jvm.library)
}

dependencies {
    api(projects.core.model)
    api(projects.platform.common)

    implementation(libs.javax.inject)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
