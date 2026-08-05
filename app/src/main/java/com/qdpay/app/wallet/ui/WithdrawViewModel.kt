package com.qdpay.app.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.toUserFacingMessage
import com.qdpay.app.wallet.data.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WithdrawUiState(
    val amount: String = "",
    val pin: String = "",
    val description: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isDone: Boolean = false
)

@HiltViewModel
class WithdrawViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WithdrawUiState())
    val uiState: StateFlow<WithdrawUiState> = _uiState.asStateFlow()

    fun onAmountChanged(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.value = _uiState.value.copy(amount = value, error = null)
        }
    }

    fun onPinChanged(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(pin = value, error = null)
        }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun submit() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        val validationError = when {
            amount == null || amount <= 0.0 -> "Enter a valid amount"
            state.pin.length != 6 -> "Enter your 6-digit PIN"
            else -> null
        }
        if (validationError != null) {
            _uiState.value = state.copy(error = validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                walletRepository.withdraw(amount!!, state.pin, state.description.ifBlank { null })
                _uiState.value = _uiState.value.copy(isLoading = false, isDone = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.toUserFacingMessage())
            }
        }
    }
}
