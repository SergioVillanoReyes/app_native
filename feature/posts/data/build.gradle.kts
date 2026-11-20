plugins {
    id("native.android.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}
android { namespace = "com.example.nativeposts.feature.posts.data" }
dependencies {
    implementation(project(":feature:posts:domain"))
    implementation(project(":core:common"))
    implementation(project(":core:network"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    testImplementation(project(":core:testing"))
    testImplementation(libs.mockwebserver)
    testImplementation(libs.retrofit.serialization)
}
