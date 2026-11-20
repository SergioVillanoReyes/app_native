plugins { id("native.android.library"); id("native.android.compose") }
android { namespace = "com.example.nativeposts.core.ui" }
dependencies {
    implementation(project(":core:common"))
    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}
