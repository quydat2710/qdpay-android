package com.qdpay.app.auth.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class SetProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val dateOfBirth: String = "",
    val referralCode: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val error: String? = null,
    val validated: Boolean = false
)

@HiltViewModel
class SetProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val preAuthToken: String = savedStateHandle.get<String>("preAuthToken").orEmpty()

    private val _uiState = MutableStateFlow(SetProfileUiState())
    val uiState: StateFlow<SetProfileUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(value: String) {
        _uiState.value = _uiState.value.copy(fullName = value, error = null)
    }

    fun onEmailChanged(value: String) {
        _uiState.value = _uiState.value.copy(email = value, error = null)
    }

    fun onDateOfBirthChanged(value: String) {
        _uiState.value = _uiState.value.copy(dateOfBirth = value, error = null)
    }

    fun onReferralCodeChanged(value: String) {
        _uiState.value = _uiState.value.copy(referralCode = value, error = null)
    }

    fun onPasswordChanged(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null)
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, error = null)
    }

    fun submit() {
        val state = _uiState.value
        if (state.fullName.isBlank()) {
            _uiState.value = state.copy(error = "Vui lòng nhập Họ và tên đầy đủ")
            return
        }
        if (state.password.length < 6) {
            _uiState.value = state.copy(error = "Mật khẩu phải có ít nhất 6 ký tự")
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.value = state.copy(error = "Mật khẩu xác nhận không trùng khớp")
            return
        }
        _uiState.value = state.copy(validated = true)
    }
}
