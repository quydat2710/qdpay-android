package com.qdpay.app.navigation

import androidx.lifecycle.ViewModel
import com.qdpay.app.auth.TokenStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    tokenStore: TokenStore
) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean> = tokenStore.isLoggedIn
}
