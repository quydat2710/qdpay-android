package com.qdpay.app.wallet.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.toUserFacingMessage
import com.qdpay.app.wallet.data.RecentRecipientResponse
import com.qdpay.app.wallet.data.SavedRecipientResponse
import com.qdpay.app.wallet.data.WalletRepository
import com.qdpay.app.wallet.data.WalletTransactionResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private val PHONE_REGEX = Regex("^0\\d{9}$")
private val ACCOUNT_NUMBER_REGEX = Regex("^[1-9]\\d{9}$")

sealed interface TransferOutcome {
    data class Success(val transaction: WalletTransactionResponse) : TransferOutcome
    data class Failure(val message: String, val attemptedAtEpochMillis: Long) : TransferOutcome
}

data class TransferUiState(
    val receiverIdentifier: String = "",
    val isLookingUpReceiver: Boolean = false,
    val resolvedReceiverName: String? = null,
    val receiverNotFound: Boolean = false,
    val recentRecipients: List<RecentRecipientResponse> = emptyList(),
    val savedRecipients: List<SavedRecipientResponse> = emptyList(),
    val saveRecipientAfterTransfer: Boolean = false,

    val amount: String = "",
    val description: String = "",
    val isDescriptionEditedByUser: Boolean = false,

    val pin: String = "",
    val isSubmitting: Boolean = false,
    val result: TransferOutcome? = null,
    val error: String? = null
) {
    val isPhoneIdentifier: Boolean get() = PHONE_REGEX.matches(receiverIdentifier)
    val isAccountNumberIdentifier: Boolean get() = ACCOUNT_NUMBER_REGEX.matches(receiverIdentifier)
    val hasValidReceiverFormat: Boolean get() = isPhoneIdentifier || isAccountNumberIdentifier
    val canProceedFromRecipientStep: Boolean get() =
        hasValidReceiverFormat && resolvedReceiverName != null && !isLookingUpReceiver
    val canProceedFromAmountStep: Boolean get() = (amount.toDoubleOrNull() ?: 0.0) > 0.0
    val canSubmit: Boolean get() =
        canProceedFromRecipientStep && canProceedFromAmountStep && pin.length == 6 && !isSubmitting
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
        loadRecentRecipients()
        loadSavedRecipients()
    }

    private fun loadRecentRecipients() {
        viewModelScope.launch {
            try {
                val recents = walletRepository.recentRecipients()
                _uiState.update { it.copy(recentRecipients = recents) }
            } catch (e: Exception) {
                // Non-critical list; the flow must work even if this fails.
            }
        }
    }

    private fun loadSavedRecipients() {
        viewModelScope.launch {
            try {
                val saved = walletRepository.savedRecipients()
                _uiState.update { it.copy(savedRecipients = saved) }
            } catch (e: Exception) {
                // Non-critical list; the flow must work even if this fails.
            }
        }
    }

    fun onSaveRecipientToggled(value: Boolean) {
        _uiState.update { it.copy(saveRecipientAfterTransfer = value) }
    }

    fun deleteSavedRecipient(publicId: String) {
        viewModelScope.launch {
            try {
                walletRepository.deleteSavedRecipient(publicId)
                _uiState.update { state ->
                    state.copy(savedRecipients = state.savedRecipients.filterNot { it.id == publicId })
                }
            } catch (e: Exception) {
                // Best-effort; the sheet simply keeps showing the entry if deletion failed.
            }
        }
    }

    fun onReceiverIdentifierChanged(value: String) {
        _uiState.update {
            it.copy(
                receiverIdentifier = value,
                error = null,
                resolvedReceiverName = null,
                receiverNotFound = false
            )
        }
        lookupJob?.cancel()
        if (_uiState.value.hasValidReceiverFormat) lookupReceiver()
    }

    private fun lookupReceiver() {
        val state = _uiState.value
        lookupJob = viewModelScope.launch {
            _uiState.update { it.copy(isLookingUpReceiver = true) }
            try {
                val result = if (state.isAccountNumberIdentifier) {
                    walletRepository.lookup(accountNumber = state.receiverIdentifier)
                } else {
                    walletRepository.lookup(phoneNumber = state.receiverIdentifier)
                }
                val resolvedName = result.fullName ?: result.phoneNumberMasked
                _uiState.update {
                    it.copy(
                        isLookingUpReceiver = false,
                        resolvedReceiverName = resolvedName,
                        receiverNotFound = false,
                        description = if (!it.isDescriptionEditedByUser) resolvedName else it.description
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLookingUpReceiver = false,
                        resolvedReceiverName = null,
                        receiverNotFound = true
                    )
                }
            }
        }
    }

    fun onAmountChanged(value: String) {
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.update { it.copy(amount = value, error = null) }
        }
    }

    fun onPinChanged(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.update { it.copy(pin = value, error = null) }
        }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value, isDescriptionEditedByUser = true) }
    }

    fun retryAfterFailure() {
        _uiState.update { it.copy(pin = "", result = null, error = null) }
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
            _uiState.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            try {
                val transaction = walletRepository.transfer(
                    receiverPhoneNumber = state.receiverIdentifier.takeIf { state.isPhoneIdentifier },
                    receiverAccountNumber = state.receiverIdentifier.takeIf { state.isAccountNumberIdentifier },
                    amount = amount!!,
                    pin = state.pin,
                    description = state.description.ifBlank { null }
                )
                _uiState.update {
                    it.copy(isSubmitting = false, result = TransferOutcome.Success(transaction))
                }
                if (state.saveRecipientAfterTransfer) {
                    try {
                        walletRepository.saveRecipient(
                            receiverPhoneNumber = state.receiverIdentifier.takeIf { state.isPhoneIdentifier },
                            receiverAccountNumber = state.receiverIdentifier.takeIf { state.isAccountNumberIdentifier },
                            nickname = state.resolvedReceiverName ?: state.receiverIdentifier
                        )
                    } catch (e: Exception) {
                        // Best-effort (e.g. already saved) - never blocks the main transfer flow.
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        result = TransferOutcome.Failure(e.toUserFacingMessage(), System.currentTimeMillis())
                    )
                }
            }
        }
    }
}
