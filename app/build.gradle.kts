plugins {
    id("native.android.application")
    id("native.android.compose")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

abstract class GenerateDebugNetworkSecurityConfig : DefaultTask() {
    @get:Input
    abstract val apiHost: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val resource = outputDirectory.file("xml/network_security_config.xml").get().asFile
        resource.parentFile.mkdirs()
        resource.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <network-security-config>
                <base-config cleartextTrafficPermitted="false" />
                <domain-config cleartextTrafficPermitted="true">
                    <domain includeSubdomains="false">${apiHost.get()}</domain>
                </domain-config>
            </network-security-config>
            """.trimIndent()
        )
    }
}

val generateDebugNetworkSecurityConfig = tasks.register<GenerateDebugNetworkSecurityConfig>(
    "generateDebugNetworkSecurityConfig"
) {
    apiHost.set(rootProject.extra["debugApiHost"] as String)
    outputDirectory.set(layout.buildDirectory.dir("generated/res/debugNetworkSecurity"))
}

androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(
            generateDebugNetworkSecurityConfig,
            GenerateDebugNetworkSecurityConfig::outputDirectory
        )
    }
}

android {
    namespace = "com.nativeauth"
    defaultConfig {
        applicationId = "com.nativeauth"
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "com.nativeauth.HiltTestRunner"
    }
}
dependencies {
    implementation(libs.serialization.json)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    androidTestImplementation(project(":feature:auth:domain"))
    implementation(project(":feature:auth:presentation"))
    implementation(project(":feature:auth:data"))
    implementation(project(":core:ui"))
    implementation(project(":feature:home"))
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.espresso.core)
    debugImplementation(libs.compose.ui.test.manifest)
}
