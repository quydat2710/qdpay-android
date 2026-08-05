package com.qdpay.app.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import com.qdpay.app.wallet.data.WalletRepository
import com.qdpay.app.wallet.data.WalletTransactionResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionHistoryUiState(
    val transactions: List<WalletTransactionResponse> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val walletRepository: WalletRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    init {
        load(page = 0, append = false)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.page + 1 >= state.totalPages) return
        load(page = state.page + 1, append = true)
    }

    private fun load(page: Int, append: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = !append, isLoadingMore = append, error = null)
            try {
                val result = walletRepository.transactions(page, 20)
                _uiState.value = _uiState.value.copy(
                    transactions = if (append) _uiState.value.transactions + result.content else result.content,
                    page = result.page,
                    totalPages = result.totalPages,
                    isLoading = false,
                    isLoadingMore = false
                )
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, isLoadingMore = false, error = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, isLoadingMore = false, error = "Network error. Please try again.")
            }
        }
    }
}
