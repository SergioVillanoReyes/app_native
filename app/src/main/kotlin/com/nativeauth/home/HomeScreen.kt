package com.nativeauth.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.nativeauth.R

@Composable
internal fun HomeScreen() {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding()) { Text(stringResource(R.string.home_title)) }
    }
}
