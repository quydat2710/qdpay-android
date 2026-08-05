package com.qdpay.app.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ApiError? = null
)

@Serializable
data class ApiError(
    val code: String,
    val message: String
)

// Extends RuntimeException, not Exception - Kotlin has no checked-exception concept, and
// extending the checked Exception trips up Mockito's thenThrow() via Java interop.
class ApiException(val code: String, override val message: String) : RuntimeException(message)

fun <T> ApiResponse<T>.unwrap(): T {
    if (success && data != null) return data
    throw ApiException(error?.code ?: "UNKNOWN", error?.message ?: "Unknown error")
}

/** For endpoints whose success response carries no meaningful data (e.g. register-otp). */
fun ApiResponse<*>.unwrapUnit() {
    if (!success) throw ApiException(error?.code ?: "UNKNOWN", error?.message ?: "Unknown error")
}
