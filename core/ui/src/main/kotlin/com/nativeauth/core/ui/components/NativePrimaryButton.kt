package com.nativeauth.core.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Composable
fun NativePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val dimensions = NativeDesignSystem.current.dimensions
    Button(onClick, modifier.heightIn(min = dimensions.controlMinHeight), enabled = enabled,
        shape = RoundedCornerShape(dimensions.controlRadius), content = content)
}
