plugins {
    id("native.android.library")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.nativeauth.core.network"
    buildFeatures { buildConfig = true }
    defaultConfig { buildConfigField("String", "BASE_URL", "\"https://example.com/\"") }
    buildTypes {
        getByName("debug") {
            buildConfigField("String", "BASE_URL", "\"http://localhost:5186/api/\"")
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
