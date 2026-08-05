package com.qdpay.app.navigation

import kotlinx.serialization.Serializable

@Serializable object PhoneEntryRoute
@Serializable data class OtpVerifyRoute(val phoneNumber: String)
@Serializable data class SetupPassPinRoute(val preAuthToken: String)
@Serializable object LoginRoute
@Serializable object HomeRoute
@Serializable object KycPromptRoute
@Serializable object KycCaptureRoute
@Serializable object KycStatusRoute
@Serializable object TransferRoute
@Serializable object DepositRoute
@Serializable object WithdrawRoute
@Serializable object QrScanRoute
