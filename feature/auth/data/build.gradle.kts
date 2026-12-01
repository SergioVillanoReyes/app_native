plugins {
    id("native.android.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android { namespace = "com.nativeauth.feature.auth.data" }
dependencies {
    implementation(project(":feature:auth:domain"))
    implementation(libs.datastore.preferences)
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    testImplementation(project(":core:testing"))
    testImplementation(libs.mockwebserver)
    testImplementation(libs.retrofit.serialization)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
