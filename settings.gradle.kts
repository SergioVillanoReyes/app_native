pluginManagement {
    includeBuild("build-logic")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "NativeAuth"
include(":app", ":core:common", ":core:network", ":core:ui", ":core:testing")
include(":feature:auth:domain", ":feature:auth:data", ":feature:auth:presentation")
include(":core:identity", ":feature:home")
