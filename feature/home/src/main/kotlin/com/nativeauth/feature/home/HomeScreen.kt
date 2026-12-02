package com.nativeauth.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.nativeauth.core.ui.layout.AppScreenLayout

@Composable
internal fun HomeScreen() {
    AppScreenLayout(title = stringResource(R.string.home_title)) { }
}
