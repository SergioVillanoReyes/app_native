plugins {
    id("native.android.library")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.nativeauth.core.network"
    buildFeatures { buildConfig = true }
    // Placeholder until the authentication backend is defined. No requests are made yet.
    defaultConfig { buildConfigField("String", "BASE_URL", "\"https://example.com/\"") }
}
dependencies {
    implementation(project(":core:common"))
    api(libs.retrofit)
    api(libs.serialization.json)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    testImplementation(project(":core:testing"))
}
