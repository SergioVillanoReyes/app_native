plugins { id("native.jvm.library") }
dependencies {
    api(project(":core:common"))
    testImplementation(project(":core:testing"))
}

// There are no domain classes yet. Resume lint automatically when sources are added.
tasks.matching { it.name.startsWith("lint", ignoreCase = true) }.configureEach {
    onlyIf("The domain module contains Kotlin or Java sources") {
        fileTree("src") { include("**/*.kt", "**/*.java") }.files.isNotEmpty()
    }
}
