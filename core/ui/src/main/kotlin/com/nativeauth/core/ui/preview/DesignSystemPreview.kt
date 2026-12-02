package com.nativeauth.core.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.nativeauth.core.identity.BrandId
import com.nativeauth.core.identity.BrandRegistry
import com.nativeauth.core.ui.layout.AppScreenLayout
import com.nativeauth.core.ui.theme.GlassTreatment
import com.nativeauth.core.ui.theme.NativeAuthTheme

@Preview(name = "TSOFT compact light", widthDp = 360, heightDp = 640)
@Composable
private fun TsoftCompactPreview() {
    NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.TSOFT), dark = false) {
        AppScreenLayout(title = "Home") { }
    }
}

@Preview(name = "TSOFT expanded dark", widthDp = 1000, heightDp = 700)
@Composable
private fun TsoftExpandedPreview() {
    NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.TSOFT), dark = true) {
        AppScreenLayout(title = "Home") { }
    }
}

@Preview(name = "Aurora medium light", widthDp = 720, heightDp = 900)
@Composable
private fun AuroraMediumPreview() {
    NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.AURORA), dark = false) {
        AppScreenLayout(title = "Home") { }
    }
}

@Preview(name = "Aurora opaque dark large text", widthDp = 640, heightDp = 360, fontScale = 2f)
@Composable
private fun AuroraOpaquePreview() {
    NativeAuthTheme(identity = BrandRegistry.resolve(BrandId.AURORA), dark = true,
        glassTreatment = GlassTreatment.Opaque) {
        AppScreenLayout(title = "Home") { }
    }
}
