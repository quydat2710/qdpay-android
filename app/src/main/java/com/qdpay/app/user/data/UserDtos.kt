package com.qdpay.app.user.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileResponse(
    val id: String,
    val phoneNumber: String,
    val fullName: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val dateOfBirth: String? = null,
    val accountStatus: String,
    val kycStatus: String,
    val createdAt: String
)
