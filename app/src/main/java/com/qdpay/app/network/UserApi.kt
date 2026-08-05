package com.qdpay.app.network

import com.qdpay.app.user.data.UserProfileResponse
import retrofit2.http.GET

interface UserApi {

    @GET("api/v1/users/me")
    suspend fun me(): ApiResponse<UserProfileResponse>
}
