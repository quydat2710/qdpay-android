package com.qdpay.app.kyc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.kyc.data.KycRepository
import com.qdpay.app.kyc.data.KycStatusResponse
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KycStatusUiState(
    val isLoading: Boolean = true,
    val status: KycStatusResponse? = null,
    val error: String? = null
)

@HiltViewModel
class KycStatusViewModel @Inject constructor(
    private val kycRepository: KycRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KycStatusUiState())
    val uiState: StateFlow<KycStatusUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val status = kycRepository.status()
                _uiState.value = _uiState.value.copy(isLoading = false, status = status)
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Network error. Please try again.")
            }
        }
    }
}
