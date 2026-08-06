package com.qdpay.app.auth.data

import com.qdpay.app.auth.TokenStore
import com.qdpay.app.network.AuthApi
import com.qdpay.app.network.unwrap
import com.qdpay.app.network.unwrapUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore
) {
    val isLoggedIn get() = tokenStore.isLoggedIn

    suspend fun registerOtp(phoneNumber: String) {
        authApi.registerOtp(RegisterOtpRequest(phoneNumber)).unwrapUnit()
    }

    suspend fun verifyOtp(phoneNumber: String, otp: String): String {
        return authApi.verifyOtp(VerifyOtpRequest(phoneNumber, otp)).unwrap().preAuthToken
    }

    suspend fun setupPassPin(
        preAuthToken: String,
        password: String,
        pin: String,
        fullName: String? = null,
        email: String? = null,
        idCardNumber: String? = null,
        referralCode: String? = null,
        dateOfBirth: String? = null
    ) {
        val tokens = authApi.setupPassPin(
            "Bearer $preAuthToken",
            SetupPassPinRequest(
                fullName = fullName,
                email = email,
                idCardNumber = idCardNumber,
                referralCode = referralCode,
                dateOfBirth = dateOfBirth,
                password = password,
                pin = pin
            )
        ).unwrap()
        tokenStore.saveTokens(tokens.accessToken, tokens.refreshToken)
        tokenStore.markJustRegistered()
    }

    suspend fun verifyPin(pin: String) {
        authApi.verifyPin(VerifyPinRequest(pin)).unwrapUnit()
    }

    suspend fun login(phoneNumber: String, password: String) {
        val tokens = authApi.login(LoginRequest(phoneNumber, password)).unwrap()
        tokenStore.saveTokens(tokens.accessToken, tokens.refreshToken)
    }

    fun logout() {
        tokenStore.clear()
    }
}
