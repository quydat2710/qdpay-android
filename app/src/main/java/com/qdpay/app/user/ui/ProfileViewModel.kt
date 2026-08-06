package com.qdpay.app.user.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.auth.data.AuthRepository
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import com.qdpay.app.user.data.UserProfileResponse
import com.qdpay.app.user.data.UserRepository
import com.qdpay.app.security.BiometricPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileResponse? = null,
    val isBiometricEnabled: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    private val biometricPreferences: BiometricPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isBiometricEnabled = biometricPreferences.isBiometricEnabled))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                isBiometricEnabled = biometricPreferences.isBiometricEnabled
            )
            try {
                val profile = userRepository.me()
                _uiState.value = _uiState.value.copy(isLoading = false, profile = profile)
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Network error. Please try again.")
            }
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        biometricPreferences.isBiometricEnabled = enabled
        _uiState.value = _uiState.value.copy(isBiometricEnabled = enabled)
    }

    // Flips TokenStore's isLoggedIn to false; QdpayNavGraph observes that globally and
    // redirects to Login, so nothing further needs to happen here.
    fun logout() {
        authRepository.logout()
    }
}
