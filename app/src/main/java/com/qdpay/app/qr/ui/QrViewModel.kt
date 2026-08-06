package com.qdpay.app.qr.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.toUserFacingMessage
import com.qdpay.app.user.data.UserRepository
import com.qdpay.app.wallet.data.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QrUiState(
    val isLoading: Boolean = true,
    val accountNumber: String? = null,
    val fullName: String? = null,
    val error: String? = null
)

@HiltViewModel
class QrViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QrUiState())
    val uiState: StateFlow<QrUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                coroutineScope {
                    val balanceDeferred = async { walletRepository.balance() }
                    val profileDeferred = async { userRepository.me() }
                    val balance = balanceDeferred.await()
                    val profile = profileDeferred.await()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        accountNumber = balance.accountNumber,
                        fullName = profile.fullName?.takeIf { it.isNotBlank() } ?: profile.phoneNumber
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.toUserFacingMessage())
            }
        }
    }
}
