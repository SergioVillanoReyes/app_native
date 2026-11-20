plugins { id("native.jvm.library") }
dependencies {
    api(libs.junit)
    api(libs.coroutines.test)
    api(libs.turbine)
}
