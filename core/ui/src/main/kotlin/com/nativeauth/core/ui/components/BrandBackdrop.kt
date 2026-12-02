package com.nativeauth.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import com.nativeauth.core.ui.theme.GlassColors
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Stable
internal class BackdropViewport {
    var size: Size by mutableStateOf(Size.Zero)
    var origin: Offset by mutableStateOf(Offset.Zero)
}

internal val LocalBackdropViewport = staticCompositionLocalOf<BackdropViewport?> { null }

internal fun DrawScope.drawBrandField(
    viewport: Size,
    origin: Offset,
    colors: GlassColors,
    distortion: Float = 1f,
) {
    val radius = maxOf(viewport.width, viewport.height) * 0.72f
    if (radius <= 0f) return
    fun center(x: Float, y: Float): Offset =
        Offset(viewport.width * x, viewport.height * y) * distortion - origin
    drawRect(Brush.radialGradient(
        listOf(colors.primary.copy(alpha = 0.55f), Color.Transparent),
        center = center(0.10f, 0.12f), radius = radius,
    ))
    drawRect(Brush.radialGradient(
        listOf(colors.secondary.copy(alpha = 0.48f), Color.Transparent),
        center = center(0.95f, 0.85f), radius = radius * 0.85f,
    ))
}

@Composable
fun BrandBackdrop(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val viewport = remember { BackdropViewport() }
    val background = MaterialTheme.colorScheme.background
    val glassColors = NativeDesignSystem.current.glassColors
    Box(modifier.fillMaxSize().onGloballyPositioned {
        viewport.size = Size(it.size.width.toFloat(), it.size.height.toFloat())
        viewport.origin = it.positionInRoot()
    }) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(background)
            drawBrandField(size, Offset.Zero, glassColors)
        }
        CompositionLocalProvider(LocalBackdropViewport provides viewport) { content() }
    }
}
