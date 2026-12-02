package com.nativeauth.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.nativeauth.core.identity.BrandConfiguration
import com.nativeauth.core.identity.BrandIdentity
import com.nativeauth.core.identity.BrandRegistry

@Composable
fun NativeAuthTheme(
    identity: BrandIdentity = BrandRegistry.resolve(BrandConfiguration.activeBrand),
    dark: Boolean = isSystemInDarkTheme(),
    glassTreatment: GlassTreatment = GlassTreatment.Standard,
    content: @Composable () -> Unit,
) {
    val palette = if (dark) identity.dark else identity.light
    val colors = remember(palette) {
        lightColorScheme(
            primary = Color(palette.primary),
            onPrimary = Color(palette.onPrimary),
            primaryContainer = Color(palette.primaryContainer),
            onPrimaryContainer = Color(palette.onPrimaryContainer),
            secondary = Color(palette.secondary),
            onSecondary = Color(palette.onSecondary),
            secondaryContainer = Color(palette.secondaryContainer),
            onSecondaryContainer = Color(palette.onSecondaryContainer),
            tertiary = Color(palette.tertiary),
            onTertiary = Color(palette.onTertiary),
            tertiaryContainer = Color(palette.tertiaryContainer),
            onTertiaryContainer = Color(palette.onTertiaryContainer),
            background = Color(palette.background),
            onBackground = Color(palette.onBackground),
            surface = Color(palette.surface),
            onSurface = Color(palette.onSurface),
            surfaceVariant = Color(palette.surfaceVariant),
            onSurfaceVariant = Color(palette.onSurfaceVariant),
            surfaceDim = Color(palette.surfaceDim),
            surfaceBright = Color(palette.surfaceBright),
            surfaceContainerLowest = Color(palette.surfaceContainerLowest),
            surfaceContainerLow = Color(palette.surfaceContainerLow),
            surfaceContainer = Color(palette.surfaceContainer),
            surfaceContainerHigh = Color(palette.surfaceContainerHigh),
            surfaceContainerHighest = Color(palette.surfaceContainerHighest),
            outline = Color(palette.outline),
            outlineVariant = Color(palette.outlineVariant),
            error = Color(palette.error),
            onError = Color(palette.onError),
            errorContainer = Color(palette.errorContainer),
            onErrorContainer = Color(palette.onErrorContainer),
            inverseSurface = Color(palette.inverseSurface),
            inverseOnSurface = Color(palette.inverseOnSurface),
            inversePrimary = Color(palette.inversePrimary),
            scrim = Color(palette.scrim),
            surfaceTint = Color(palette.primary),
        )
    }
    val values = remember(identity, dark, glassTreatment) {
        DesignSystemValues(identity, dark, glassTreatment,
            GlassColors(Color(palette.glassPrimary), Color(palette.glassSecondary)))
    }
    CompositionLocalProvider(LocalDesignSystem provides values) {
        MaterialTheme(colorScheme = colors, typography = NativeTypography, shapes = NativeShapes, content = content)
    }
}
