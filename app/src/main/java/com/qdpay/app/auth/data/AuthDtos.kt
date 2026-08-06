package com.qdpay.app.auth.data

import kotlinx.serialization.Serializable

@Serializable
data class RegisterOtpRequest(val phoneNumber: String)

@Serializable
data class VerifyOtpRequest(val phoneNumber: String, val otp: String)

@Serializable
data class PreAuthTokenResponse(val preAuthToken: String)

@Serializable
data class SetupPassPinRequest(
    val fullName: String? = null,
    val email: String? = null,
    val idCardNumber: String? = null,
    val referralCode: String? = null,
    val dateOfBirth: String? = null,
    val password: String,
    val pin: String
)

@Serializable
data class VerifyPinRequest(val pin: String)

@Serializable
data class LoginRequest(val phoneNumber: String, val password: String)

@Serializable
data class RefreshTokenRequest(val refreshToken: String)

@Serializable
data class TokenResponse(val accessToken: String, val refreshToken: String, val tokenType: String)
