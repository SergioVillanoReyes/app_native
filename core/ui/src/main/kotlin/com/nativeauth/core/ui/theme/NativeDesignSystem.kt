package com.nativeauth.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.nativeauth.core.identity.BrandIdentity

@Immutable
data class DesignSystemValues(
    val identity: BrandIdentity,
    val dark: Boolean,
    val glassTreatment: GlassTreatment,
    val glassColors: GlassColors,
    val spacing: DesignSpacing = DesignSpacing(),
    val dimensions: DesignDimensions = DesignDimensions(),
)

internal val LocalDesignSystem = staticCompositionLocalOf<DesignSystemValues> {
    error("NativeAuthTheme is required")
}

object NativeDesignSystem {
    val current: DesignSystemValues
        @Composable @ReadOnlyComposable get() = LocalDesignSystem.current
}
