package com.qdpay.app.kyc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.kyc.data.KycRepository
import com.qdpay.app.kyc.data.KycUploadResponse
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class KycCaptureStep { FRONT, BACK, SELFIE, REVIEW }

data class KycCaptureUiState(
    val step: KycCaptureStep = KycCaptureStep.FRONT,
    val frontCardFile: File? = null,
    val backCardFile: File? = null,
    val faceImgFile: File? = null,
    val isUploading: Boolean = false,
    val error: String? = null,
    val result: KycUploadResponse? = null
)

@HiltViewModel
class KycCaptureViewModel @Inject constructor(
    private val kycRepository: KycRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KycCaptureUiState())
    val uiState: StateFlow<KycCaptureUiState> = _uiState.asStateFlow()

    fun onFrontCaptured(file: File) {
        _uiState.value = _uiState.value.copy(frontCardFile = file, step = KycCaptureStep.BACK)
    }

    fun onBackCaptured(file: File) {
        _uiState.value = _uiState.value.copy(backCardFile = file, step = KycCaptureStep.SELFIE)
    }

    fun onSelfieCaptured(file: File) {
        _uiState.value = _uiState.value.copy(faceImgFile = file, step = KycCaptureStep.REVIEW)
    }

    fun retake(step: KycCaptureStep) {
        _uiState.value = _uiState.value.copy(step = step)
    }

    fun submit() {
        val state = _uiState.value
        val front = state.frontCardFile ?: return
        val back = state.backCardFile ?: return
        val selfie = state.faceImgFile ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true, error = null)
            try {
                val result = kycRepository.upload(front, back, selfie)
                _uiState.value = _uiState.value.copy(isUploading = false, result = result)
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isUploading = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isUploading = false, error = "Network error. Please try again.")
            }
        }
    }
}
