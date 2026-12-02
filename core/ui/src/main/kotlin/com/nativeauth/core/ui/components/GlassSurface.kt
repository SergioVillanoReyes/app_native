package com.nativeauth.core.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nativeauth.core.ui.theme.GlassTreatment
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    radius: Dp = NativeDesignSystem.current.dimensions.panelRadius,
    content: @Composable BoxScope.() -> Unit,
) {
    val design = NativeDesignSystem.current
    val viewport = LocalBackdropViewport.current
    var panelOrigin by remember { mutableStateOf(Offset.Zero) }
    val opaque = design.glassTreatment == GlassTreatment.Opaque || Build.VERSION.SDK_INT < Build.VERSION_CODES.S
    val shape = RoundedCornerShape(radius)
    val tint = MaterialTheme.colorScheme.surface.copy(alpha = when {
        opaque -> 0.96f
        design.dark -> 0.90f
        else -> 0.86f
    })
    val edge = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f),
        design.glassColors.primary.copy(alpha = 0.22f), Color.White.copy(alpha = 0.30f)))
    Box(modifier
        .onGloballyPositioned { panelOrigin = it.positionInRoot() }
        .shadow(12.dp, shape).clip(shape)
        .border(1.dp, edge, shape)) {
        Canvas(Modifier.matchParentSize().then(if (!opaque) {
            Modifier.blur(18.dp, BlurredEdgeTreatment.Unbounded)
        } else Modifier)) {
            drawBrandField(viewport?.size ?: size,
                panelOrigin - (viewport?.origin ?: panelOrigin), design.glassColors, distortion = 1.025f)
        }
        Box(Modifier.matchParentSize().background(tint))
        Box(Modifier.matchParentSize().border(1.dp,
            Color.White.copy(alpha = if (design.dark) 0.12f else 0.30f), RoundedCornerShape(radius - 1.dp)))
        content()
    }
}
