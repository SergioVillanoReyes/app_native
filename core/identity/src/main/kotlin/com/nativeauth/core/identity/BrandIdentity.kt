package com.nativeauth.core.identity

enum class BrandId { TSOFT, AURORA }

data class BrandIdentity(
    val id: BrandId,
    val nameResource: Int,
    val logoResource: Int,
    val light: BrandPalette,
    val dark: BrandPalette,
)

data class BrandPalette(
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val secondary: Int,
    val onSecondary: Int,
    val secondaryContainer: Int,
    val onSecondaryContainer: Int,
    val tertiary: Int,
    val onTertiary: Int,
    val tertiaryContainer: Int,
    val onTertiaryContainer: Int,
    val background: Int,
    val onBackground: Int,
    val surface: Int,
    val onSurface: Int,
    val surfaceVariant: Int,
    val onSurfaceVariant: Int,
    val surfaceDim: Int,
    val surfaceBright: Int,
    val surfaceContainerLowest: Int,
    val surfaceContainerLow: Int,
    val surfaceContainer: Int,
    val surfaceContainerHigh: Int,
    val surfaceContainerHighest: Int,
    val outline: Int,
    val outlineVariant: Int,
    val error: Int,
    val onError: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    val inverseSurface: Int,
    val inverseOnSurface: Int,
    val inversePrimary: Int,
    val scrim: Int,
    val glassPrimary: Int,
    val glassSecondary: Int,
)

internal fun mixColor(base: Int, accent: Int, fraction: Float): Int {
    fun channel(shift: Int): Int = (((base ushr shift) and 255) * (1 - fraction) +
        ((accent ushr shift) and 255) * fraction).toInt()
    return (255 shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

internal fun createPalette(
    primary: Int, onPrimary: Int, primaryContainer: Int, onPrimaryContainer: Int,
    secondary: Int, background: Int, surface: Int, text: Int, outline: Int,
    inverseSurface: Int, inverseText: Int, inversePrimary: Int, dark: Boolean,
): BrandPalette {
    val secondaryContainer = mixColor(surface, secondary, if (dark) 0.25f else 0.12f)
    return BrandPalette(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryContainer, onPrimaryContainer = onPrimaryContainer,
        secondary = secondary, onSecondary = if (dark) background else 0xFFFFFFFF.toInt(),
        secondaryContainer = secondaryContainer, onSecondaryContainer = text,
        tertiary = secondary, onTertiary = if (dark) background else 0xFFFFFFFF.toInt(),
        tertiaryContainer = secondaryContainer, onTertiaryContainer = text,
        background = background, onBackground = text, surface = surface, onSurface = text,
        surfaceVariant = mixColor(surface, primary, 0.08f), onSurfaceVariant = text,
        surfaceDim = mixColor(surface, primary, 0.10f), surfaceBright = surface,
        surfaceContainerLowest = surface, surfaceContainerLow = mixColor(surface, primary, 0.02f),
        surfaceContainer = mixColor(surface, primary, 0.04f),
        surfaceContainerHigh = mixColor(surface, primary, 0.06f),
        surfaceContainerHighest = mixColor(surface, primary, 0.08f),
        outline = outline, outlineVariant = mixColor(surface, outline, 0.40f),
        error = if (dark) 0xFFFFB4AB.toInt() else 0xFFBA1A1A.toInt(),
        onError = if (dark) 0xFF690005.toInt() else 0xFFFFFFFF.toInt(),
        errorContainer = if (dark) 0xFF93000A.toInt() else 0xFFFFDAD6.toInt(),
        onErrorContainer = if (dark) 0xFFFFDAD6.toInt() else 0xFF410002.toInt(),
        inverseSurface = inverseSurface, inverseOnSurface = inverseText, inversePrimary = inversePrimary,
        scrim = 0xFF000000.toInt(), glassPrimary = primary, glassSecondary = secondary,
    )
}
