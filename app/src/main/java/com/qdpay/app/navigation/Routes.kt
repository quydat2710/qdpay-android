package com.qdpay.app.navigation

import kotlinx.serialization.Serializable

@Serializable object PhoneEntryRoute
@Serializable data class OtpVerifyRoute(val phoneNumber: String)
@Serializable data class SetProfileRoute(val preAuthToken: String)
@Serializable data class SetupPassPinRoute(
    val preAuthToken: String,
    val password: String,
    val fullName: String,
    val email: String,
    val referralCode: String,
    val dateOfBirth: String
)
@Serializable object LoginRoute
@Serializable object HomeRoute
@Serializable object KycPromptRoute
@Serializable object KycCaptureRoute
@Serializable object KycStatusRoute
@Serializable data class TransferGraphRoute(
    val prefillPhoneNumber: String = "",
    val prefillAccountNumber: String = "",
    val prefillAmount: String = ""
)
@Serializable object TransferDetailsRoute
@Serializable object TransferReviewRoute
@Serializable object TransferPinRoute
@Serializable object TransferResultRoute
@Serializable object DepositRoute
@Serializable object WithdrawRoute
@Serializable object QrScanRoute
