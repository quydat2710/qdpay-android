package com.qdpay.app.kyc.data

import kotlinx.serialization.Serializable

@Serializable
data class KycUploadResponse(
    val idCardNumber: String,
    val fullName: String,
    val dob: String,
    val address: String,
    val confidenceScore: Double,
    val kycStatus: String
)

@Serializable
data class KycStatusResponse(
    val kycStatus: String,
    val verifiedAt: String? = null
)
