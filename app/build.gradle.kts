plugins {
    id("native.android.application")
    id("native.android.compose")
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.example.nativeposts"
    defaultConfig {
        applicationId = "com.example.nativeposts"
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "com.example.nativeposts.HiltTestRunner"
    }
}
dependencies {
    implementation(project(":feature:posts:presentation"))
    implementation(project(":feature:posts:data"))
    implementation(project(":core:ui"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    androidTestImplementation(project(":feature:posts:domain"))
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.espresso.core)
    debugImplementation(libs.compose.ui.test.manifest)
}
