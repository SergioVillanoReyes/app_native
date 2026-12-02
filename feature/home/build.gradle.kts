plugins { id("native.android.library"); id("native.android.compose") }
android { namespace = "com.nativeauth.feature.home" }
dependencies { implementation(project(":core:ui")) }
