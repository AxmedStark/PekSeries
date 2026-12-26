plugins {
    alias(libs.plugins.pek.android.benchmark)
}

android {
    namespace = "az.pekstudios.pekseries.benchmark"
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.junit)
}
