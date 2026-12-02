package com.nativeauth.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class DesignSpacing(
    val xSmall: Dp = 4.dp, val small: Dp = 8.dp, val medium: Dp = 12.dp,
    val large: Dp = 16.dp, val xLarge: Dp = 24.dp, val xxLarge: Dp = 32.dp,
    val section: Dp = 48.dp,
)

@Immutable
data class DesignDimensions(
    val controlMinHeight: Dp = 56.dp, val headerMinHeight: Dp = 72.dp,
    val formMaxWidth: Dp = 440.dp, val loginMaxWidth: Dp = 1040.dp,
    val controlRadius: Dp = 16.dp, val panelRadius: Dp = 28.dp,
    val headerRadius: Dp = 24.dp,
)

@Immutable
data class GlassColors(val primary: Color, val secondary: Color)

enum class GlassTreatment { Standard, Opaque }

internal val NativeTypography = Typography(
    headlineLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp, lineHeight = 34.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontSize = 16.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium,
        fontSize = 16.sp, lineHeight = 24.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.Default, fontSize = 14.sp, lineHeight = 20.sp),
)

internal val NativeShapes = Shapes(
    small = RoundedCornerShape(16.dp), medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(28.dp), extraLarge = RoundedCornerShape(28.dp),
)
