package com.qdpay.app.notification.data

import com.qdpay.app.network.NotificationApi
import com.qdpay.app.network.unwrap
import com.qdpay.app.network.unwrapUnit
import com.qdpay.app.wallet.data.PageResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationApi: NotificationApi
) {
    suspend fun list(page: Int, size: Int): PageResponse<NotificationResponse> =
        notificationApi.list(page, size).unwrap()

    suspend fun unreadCount(): Long =
        notificationApi.unreadCount().unwrap().count

    suspend fun markAsRead(id: String) =
        notificationApi.markAsRead(id).unwrapUnit()

    suspend fun markAllAsRead() =
        notificationApi.markAllAsRead().unwrapUnit()
}
