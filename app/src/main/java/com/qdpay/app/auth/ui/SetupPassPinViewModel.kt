package com.qdpay.app.auth.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.auth.data.AuthRepository
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import com.qdpay.app.network.toUserFacingMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SetupPassPinUiState(
    val pin: String = "",
    val confirmPin: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isDone: Boolean = false
)

@HiltViewModel
class SetupPassPinViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupPassPinUiState())
    val uiState: StateFlow<SetupPassPinUiState> = _uiState.asStateFlow()

    fun onPinChanged(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(pin = value, error = null)
        }
    }

    fun onConfirmPinChanged(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.value = _uiState.value.copy(confirmPin = value, error = null)
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.pin.length != 6) {
            _uiState.value = state.copy(error = "Mã PIN phải bao gồm đúng 6 chữ số")
            return
        }
        if (state.pin != state.confirmPin) {
            _uiState.value = state.copy(error = "Mã PIN xác nhận không trùng khớp")
            return
        }

        val preAuthToken = savedStateHandle.get<String>("preAuthToken").orEmpty()
        val password = savedStateHandle.get<String>("password").orEmpty()
        val fullName = savedStateHandle.get<String>("fullName").orEmpty()
        val email = savedStateHandle.get<String>("email").orEmpty()
        val referralCode = savedStateHandle.get<String>("referralCode").orEmpty()
        val dateOfBirth = savedStateHandle.get<String>("dateOfBirth").orEmpty()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                authRepository.setupPassPin(
                    preAuthToken = preAuthToken,
                    password = password,
                    pin = state.pin,
                    fullName = fullName.ifBlank { null },
                    email = email.ifBlank { null },
                    referralCode = referralCode.ifBlank { null },
                    dateOfBirth = dateOfBirth.ifBlank { null }
                )
                _uiState.value = _uiState.value.copy(isLoading = false, isDone = true)
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.toUserFacingMessage())
            }
        }
    }
}
