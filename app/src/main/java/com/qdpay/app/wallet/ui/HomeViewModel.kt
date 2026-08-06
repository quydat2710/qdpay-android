package com.qdpay.app.wallet.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.auth.TokenStore
import com.qdpay.app.auth.data.AuthRepository
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import com.qdpay.app.network.toUserFacingMessage
import com.qdpay.app.notification.data.NotificationRepository
import com.qdpay.app.user.data.UserRepository
import com.qdpay.app.wallet.data.RecentRecipientResponse
import com.qdpay.app.wallet.data.WalletBalanceResponse
import com.qdpay.app.wallet.data.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val balance: WalletBalanceResponse? = null,
    val phoneNumber: String? = null,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val kycStatus: String? = null,
    val unreadNotificationCount: Long = 0,
    val recentRecipients: List<RecentRecipientResponse> = emptyList(),
    val showWelcomeMessage: Boolean = false,
    val isBalanceUnlocked: Boolean = false,
    val isBalanceVisible: Boolean = false,
    val isPinVerifying: Boolean = false,
    val pinDialogError: String? = null,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
        tokenStore.justRegistered.onEach { justRegistered ->
            _uiState.value = _uiState.value.copy(showWelcomeMessage = justRegistered)
        }.launchIn(viewModelScope)
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                coroutineScope {
                    val balanceDeferred = async { walletRepository.balance() }
                    val profileDeferred = async { userRepository.me() }
                    val unreadCountDeferred = async { notificationRepository.unreadCount() }
                    val recentRecipientsDeferred = async { walletRepository.recentRecipients() }
                    val balance = balanceDeferred.await()
                    val profile = profileDeferred.await()
                    val unreadCount = unreadCountDeferred.await()
                    val recentRecipients = recentRecipientsDeferred.await()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        balance = balance,
                        phoneNumber = profile.phoneNumber,
                        fullName = profile.fullName,
                        avatarUrl = profile.avatarUrl,
                        kycStatus = profile.kycStatus,
                        unreadNotificationCount = unreadCount,
                        recentRecipients = recentRecipients
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.toUserFacingMessage())
            }
        }
    }

    fun consumeWelcomeMessage() {
        tokenStore.consumeJustRegistered()
    }

    /** Only meaningful once already unlocked this session — toggling before that is a no-op, the
     *  screen should prompt for the PIN instead (see [verifyPinAndUnlock]). */
    fun toggleBalanceVisibility() {
        if (!_uiState.value.isBalanceUnlocked) return
        _uiState.value = _uiState.value.copy(isBalanceVisible = !_uiState.value.isBalanceVisible)
    }

    fun verifyPinAndUnlock(pin: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPinVerifying = true, pinDialogError = null)
            try {
                authRepository.verifyPin(pin)
                _uiState.value = _uiState.value.copy(
                    isPinVerifying = false,
                    isBalanceUnlocked = true,
                    isBalanceVisible = true
                )
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isPinVerifying = false, pinDialogError = e.friendlyMessage())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isPinVerifying = false, pinDialogError = e.toUserFacingMessage())
            }
        }
    }

    fun clearPinDialogError() {
        _uiState.value = _uiState.value.copy(pinDialogError = null)
    }
}
