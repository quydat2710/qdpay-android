package com.qdpay.app.notification.data

import kotlinx.serialization.Serializable

@Serializable
data class NotificationResponse(
    val id: String,
    val type: String,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String
)

@Serializable
data class UnreadCountResponse(
    val count: Long
)
