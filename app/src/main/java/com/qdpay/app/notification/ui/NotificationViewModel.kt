package com.qdpay.app.notification.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qdpay.app.network.ApiException
import com.qdpay.app.network.friendlyMessage
import com.qdpay.app.notification.data.NotificationRepository
import com.qdpay.app.notification.data.NotificationResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationUiState(
    val notifications: List<NotificationResponse> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val unreadCount: Long = 0,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        load(page = 0, append = false)
        loadUnreadCount()
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.page + 1 >= state.totalPages) return
        load(page = state.page + 1, append = true)
    }

    fun markAsRead(id: String) {
        val target = _uiState.value.notifications.firstOrNull { it.id == id } ?: return
        if (target.isRead) return
        viewModelScope.launch {
            try {
                notificationRepository.markAsRead(id)
                _uiState.value = _uiState.value.copy(
                    notifications = _uiState.value.notifications.map {
                        if (it.id == id) it.copy(isRead = true) else it
                    },
                    unreadCount = (_uiState.value.unreadCount - 1).coerceAtLeast(0)
                )
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(error = e.friendlyMessage())
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                notificationRepository.markAllAsRead()
                _uiState.value = _uiState.value.copy(
                    notifications = _uiState.value.notifications.map { it.copy(isRead = true) },
                    unreadCount = 0
                )
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(error = e.friendlyMessage())
            }
        }
    }

    private fun load(page: Int, append: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = !append, isLoadingMore = append, error = null)
            try {
                val result = notificationRepository.list(page, 20)
                _uiState.value = _uiState.value.copy(
                    notifications = if (append) _uiState.value.notifications + result.content else result.content,
                    page = result.page,
                    totalPages = result.totalPages,
                    isLoading = false,
                    isLoadingMore = false
                )
            } catch (e: ApiException) {
                _uiState.value = _uiState.value.copy(isLoading = false, isLoadingMore = false, error = e.friendlyMessage())
            }
        }
    }

    private fun loadUnreadCount() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(unreadCount = notificationRepository.unreadCount())
            } catch (_: ApiException) {
                // Non-critical for the badge — the list load above already surfaces a visible error if the backend is unreachable.
            }
        }
    }
}
