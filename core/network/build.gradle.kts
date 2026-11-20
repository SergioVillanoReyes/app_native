plugins {
    id("native.android.library")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.example.nativeposts.core.network"
    buildFeatures { buildConfig = true }
    defaultConfig { buildConfigField("String", "BASE_URL", "\"https://jsonplaceholder.typicode.com/\"") }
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
