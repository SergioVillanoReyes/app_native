package com.nativeauth.core.ui.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidth { Compact, Medium, Expanded }

data class ResponsiveDimensions(
    val width: WindowWidth,
    val compactHeight: Boolean,
) {
    val outerMargin: Dp get() = when (width) {
        WindowWidth.Compact -> 16.dp
        WindowWidth.Medium -> 24.dp
        WindowWidth.Expanded -> 32.dp
    }
    val mainSpacing: Dp get() = if (compactHeight) 16.dp else outerMargin
    val contentMaxWidth: Dp get() = when (width) {
        WindowWidth.Compact -> Dp.Infinity
        WindowWidth.Medium -> 720.dp
        WindowWidth.Expanded -> 1200.dp
    }
}

fun classifyWindow(width: Dp, height: Dp): ResponsiveDimensions = ResponsiveDimensions(
    width = when {
        width < 600.dp -> WindowWidth.Compact
        width < 840.dp -> WindowWidth.Medium
        else -> WindowWidth.Expanded
    },
    compactHeight = height < 480.dp,
)

@Composable
fun ResponsiveLayout(modifier: Modifier = Modifier, content: @Composable (ResponsiveDimensions) -> Unit) {
    BoxWithConstraints(modifier) { content(classifyWindow(maxWidth, maxHeight)) }
}
