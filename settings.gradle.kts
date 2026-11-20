pluginManagement {
    includeBuild("build-logic")
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "NativePosts"
include(":app", ":core:common", ":core:network", ":core:ui", ":core:testing")
include(":feature:posts:domain", ":feature:posts:data", ":feature:posts:presentation")
