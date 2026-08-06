package com.qdpay.app.network

import com.qdpay.app.auth.data.LoginRequest
import com.qdpay.app.auth.data.PreAuthTokenResponse
import com.qdpay.app.auth.data.RefreshTokenRequest
import com.qdpay.app.auth.data.RegisterOtpRequest
import com.qdpay.app.auth.data.SetupPassPinRequest
import com.qdpay.app.auth.data.TokenResponse
import com.qdpay.app.auth.data.VerifyOtpRequest
import com.qdpay.app.auth.data.VerifyPinRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("api/v1/auth/register-otp")
    suspend fun registerOtp(@Body request: RegisterOtpRequest): ApiResponse<Unit?>

    @POST("api/v1/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): ApiResponse<PreAuthTokenResponse>

    // preAuthToken is passed explicitly rather than relying on the global auth interceptor,
    // which only ever attaches the stored ACCESS token - this call needs the one-off PRE_AUTH token.
    @POST("api/v1/auth/setup-pass-pin")
    suspend fun setupPassPin(
        @Header("Authorization") bearerPreAuthToken: String,
        @Body request: SetupPassPinRequest
    ): ApiResponse<TokenResponse>

    @POST("api/v1/auth/verify-pin")
    suspend fun verifyPin(@Body request: VerifyPinRequest): ApiResponse<Unit?>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<TokenResponse>

    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<TokenResponse>
}
