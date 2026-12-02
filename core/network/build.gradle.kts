plugins {
    id("native.android.library")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

val debugApiBaseUrl = rootProject.extra["debugApiBaseUrl"] as String

android {
    namespace = "com.nativeauth.core.network"
    buildFeatures { buildConfig = true }
    defaultConfig { buildConfigField("String", "BASE_URL", "\"https://example.com/\"") }
    buildTypes {
        getByName("debug") {
            buildConfigField("String", "BASE_URL", "\"${debugApiBaseUrl}\"")
        }
    }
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
