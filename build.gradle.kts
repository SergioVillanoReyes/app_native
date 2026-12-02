import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}

val localConfiguration = Properties().apply {
    val configurationFile = rootProject.file("local.properties")
    if (configurationFile.exists()) configurationFile.inputStream().use { load(it) }
}
val debugApiBaseUrl = providers.gradleProperty("nativeAuth.debugBaseUrl")
    .orElse(provider {
        localConfiguration.getProperty("nativeAuth.debugBaseUrl")
            ?: "http://10.0.2.2:5186/api/"
    }).get()
val debugApiUri = URI(debugApiBaseUrl)
require(
    debugApiUri.scheme in setOf("http", "https") &&
        !debugApiUri.host.isNullOrBlank() &&
        debugApiUri.rawUserInfo == null &&
        debugApiUri.rawQuery == null &&
        debugApiUri.rawFragment == null &&
        debugApiBaseUrl.endsWith("/")
) { "nativeAuth.debugBaseUrl must be an HTTP(S) base URL ending in / without credentials, query or fragment" }

extra["debugApiBaseUrl"] = debugApiUri.toASCIIString()
extra["debugApiHost"] = debugApiUri.host
