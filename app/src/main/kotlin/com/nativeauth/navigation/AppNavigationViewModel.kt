package com.nativeauth.navigation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class AppNavigationViewModel : ViewModel() {
    private val mutableCompleted = MutableStateFlow(false)
    val loginCompleted: StateFlow<Boolean> = mutableCompleted.asStateFlow()

    fun onLoginCompleted() { mutableCompleted.value = true }
}
