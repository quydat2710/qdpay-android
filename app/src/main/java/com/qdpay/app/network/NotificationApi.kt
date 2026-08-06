package com.qdpay.app.network

import com.qdpay.app.notification.data.NotificationResponse
import com.qdpay.app.notification.data.UnreadCountResponse
import com.qdpay.app.wallet.data.PageResponse
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApi {

    @GET("api/v1/notifications")
    suspend fun list(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): ApiResponse<PageResponse<NotificationResponse>>

    @GET("api/v1/notifications/unread-count")
    suspend fun unreadCount(): ApiResponse<UnreadCountResponse>

    @POST("api/v1/notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String): ApiResponse<Unit?>

    @POST("api/v1/notifications/read-all")
    suspend fun markAllAsRead(): ApiResponse<Unit?>
}
