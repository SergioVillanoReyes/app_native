package com.nativeauth.core.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.nativeauth.core.ui.theme.NativeDesignSystem

@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val dimensions = NativeDesignSystem.current.dimensions
    val surface = MaterialTheme.colorScheme.surface
    OutlinedTextField(value, onValueChange,
        modifier = modifier.heightIn(min = dimensions.controlMinHeight),
        label = label, supportingText = supportingText, isError = isError,
        enabled = enabled, singleLine = singleLine, keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation, shape = RoundedCornerShape(dimensions.controlRadius),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = surface,
            unfocusedContainerColor = surface, disabledContainerColor = surface,
            errorContainerColor = surface))
}
