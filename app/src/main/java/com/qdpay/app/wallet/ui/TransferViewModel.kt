package com.qdpay.app.wallet.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.toUserFacingMessage
import com.qdpay.app.wallet.data.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private val PHONE_REGEX = Regex("^0\\d{9}$")
private val ACCOUNT_NUMBER_REGEX = Regex("^[1-9]\\d{9}$")

data class TransferUiState(
    val receiverIdentifier: String = "",
    val amount: String = "",
    val pin: String = "",
    val description: String = "",
    val isLookingUpReceiver: Boolean = false,
    val resolvedReceiverName: String? = null,
    val receiverNotFound: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isDone: Boolean = false
) {
    val isPhoneIdentifier: Boolean get() = PHONE_REGEX.matches(receiverIdentifier)
    val isAccountNumberIdentifier: Boolean get() = ACCOUNT_NUMBER_REGEX.matches(receiverIdentifier)
    val hasValidReceiverFormat: Boolean get() = isPhoneIdentifier || isAccountNumberIdentifier
    val canSubmit: Boolean get() =
        hasValidReceiverFormat && resolvedReceiverName != null && amount.isNotBlank() && pin.length == 6 && !isLoading
}

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TransferUiState(
            receiverIdentifier = savedStateHandle.get<String>("prefillAccountNumber")?.takeIf { it.isNotBlank() }
                ?: savedStateHandle.get<String>("prefillPhoneNumber").orEmpty(),
            amount = savedStateHandle.get<String>("prefillAmount").orEmpty()
        )
    )
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    private var lookupJob: Job? = null

    init {
        if (_uiState.value.hasValidReceiverFormat) lookupReceiver()
    }

    fun onReceiverIdentifierChanged(value: String) {
        _uiState.value = _uiState.value.copy(
            receiverIdentifier = value,
            error = null,
            resolvedReceiverName = null,
            receiverNotFound = false
        )
        lookupJob?.cancel()
        if (_uiState.value.hasValidReceiverFormat) lookupReceiver()
    }

    private fun lookupReceiver() {
        val state = _uiState.value
        lookupJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLookingUpReceiver = true)
            try {
                val result = if (state.isAccountNumberIdentifier) {
                    walletRepository.lookup(accountNumber = state.receiverIdentifier)
                } else {
                    walletRepository.lookup(phoneNumber = state.receiverIdentifier)
                }
                _uiState.value = _uiState.value.copy(
                    isLookingUpReceiver = false,
                    resolvedReceiverName = result.fullName ?: result.phoneNumberMasked,
                    receiverNotFound = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLookingUpReceiver = false,
                    resolvedReceiverName = null,
                    receiverNotFound = true
                )
            }
        }
    }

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
            !state.hasValidReceiverFormat -> "Nhập số điện thoại hoặc số tài khoản người nhận hợp lệ"
            state.resolvedReceiverName == null -> "Chưa xác định được người nhận"
            amount == null || amount <= 0.0 -> "Nhập số tiền hợp lệ"
            state.pin.length != 6 -> "Nhập đủ 6 số PIN"
            else -> null
        }
        if (validationError != null) {
            _uiState.value = state.copy(error = validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                walletRepository.transfer(
                    receiverPhoneNumber = state.receiverIdentifier.takeIf { state.isPhoneIdentifier },
                    receiverAccountNumber = state.receiverIdentifier.takeIf { state.isAccountNumberIdentifier },
                    amount = amount!!,
                    pin = state.pin,
                    description = state.description.ifBlank { null }
                )
                _uiState.value = _uiState.value.copy(isLoading = false, isDone = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.toUserFacingMessage())
            }
        }
    }
}
