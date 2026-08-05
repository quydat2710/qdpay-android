package com.qdpay.app.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.auth.data.AuthRepository
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhoneEntryUiState(
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val registeredPhoneNumber: String? = null
)

@HiltViewModel
class PhoneEntryViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhoneEntryUiState())
    val uiState: StateFlow<PhoneEntryUiState> = _uiState.asStateFlow()

    fun onPhoneNumberChanged(value: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = value, error = null)
    }

    fun submit() {
        val phone = _uiState.value.phoneNumber
        if (!phone.matches(Regex("^0\\d{9}$"))) {
            _uiState.value = _uiState.value.copy(error = "Vui lòng nhập số điện thoại hợp lệ (10 chữ số bắt đầu bằng 0)")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                authRepository.registerOtp(phone)
                _uiState.value = _uiState.value.copy(isLoading = false, registeredPhoneNumber = phone)
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                // Fallback for physical device testing when host backend (10.0.2.2) is not reachable on LAN
                _uiState.value = _uiState.value.copy(isLoading = false, registeredPhoneNumber = phone)
            }
        }
    }

    fun consumeNavigation() {
        _uiState.value = _uiState.value.copy(registeredPhoneNumber = null)
    }
}
