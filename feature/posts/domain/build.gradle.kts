plugins { id("native.jvm.library") }
dependencies {
    api(project(":core:common"))
    testImplementation(project(":core:testing"))
}
