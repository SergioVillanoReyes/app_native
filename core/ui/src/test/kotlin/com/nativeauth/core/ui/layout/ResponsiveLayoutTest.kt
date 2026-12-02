package com.nativeauth.core.ui.layout

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsiveLayoutTest {
    @Test fun classifiesWidthBoundaries() {
        listOf(599 to WindowWidth.Compact, 600 to WindowWidth.Medium,
            839 to WindowWidth.Medium, 840 to WindowWidth.Expanded).forEach { (width, expected) ->
            assertEquals(expected, classifyWindow(width.dp, 700.dp).width)
        }
    }

    @Test fun compactHeightReducesSpacingWithoutChangingWidthClass() {
        val short = classifyWindow(1000.dp, 479.dp)
        val tall = classifyWindow(1000.dp, 480.dp)
        assertTrue(short.compactHeight)
        assertFalse(tall.compactHeight)
        assertEquals(WindowWidth.Expanded, short.width)
        assertEquals(16.dp, short.mainSpacing)
        assertEquals(32.dp, tall.mainSpacing)
        assertEquals(1200.dp, short.contentMaxWidth)
    }
}
