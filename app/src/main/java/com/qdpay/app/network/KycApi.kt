package com.qdpay.app.network

import com.qdpay.app.kyc.data.KycStatusResponse
import com.qdpay.app.kyc.data.KycUploadResponse
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface KycApi {

    @Multipart
    @POST("api/v1/kyc/upload")
    suspend fun upload(
        @Part frontCard: MultipartBody.Part,
        @Part backCard: MultipartBody.Part,
        @Part faceImg: MultipartBody.Part
    ): ApiResponse<KycUploadResponse>

    @GET("api/v1/kyc/status")
    suspend fun status(): ApiResponse<KycStatusResponse>
}
