package com.nativeauth.feature.auth.presentation.register

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.nativeauth.feature.auth.presentation.R

@Composable
internal fun RegisterRoute(onBack: () -> Unit, viewModel: RegisterViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val context = LocalContext.current
    val currentBack by rememberUpdatedState(onBack)
    val back = {
        viewModel.cancelAndClear()
        currentBack()
    }
    BackHandler(onBack = back)
    LaunchedEffect(viewModel, lifecycle, context) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.state.collect { current ->
                if (current.isSuccessful && viewModel.consumeSuccess()) {
                    Toast.makeText(context, R.string.register_success, Toast.LENGTH_SHORT).show()
                    currentBack()
                }
            }
        }
    }
    RegisterScreen(state, viewModel::onUsernameChanged, viewModel::onEmailChanged,
        viewModel::onPasswordChanged, viewModel::submit, back)
}
