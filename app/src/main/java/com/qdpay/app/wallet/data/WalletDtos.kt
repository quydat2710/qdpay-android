package com.qdpay.app.wallet.data

import kotlinx.serialization.Serializable

// Amounts use Double rather than a BigDecimal-backed type: VND has no fractional subunits in
// practice and realistic wallet amounts stay far within double's exact-integer range (2^53), so
// there's no precision-loss risk here. The backend still uses BigDecimal server-side, where exact
// arithmetic across many summed transactions genuinely matters — the client only ever displays or
// sends a single amount at a time, so that concern doesn't carry over.

@Serializable
data class TransferRequest(
    val receiverPhoneNumber: String? = null,
    val receiverAccountNumber: String? = null,
    val amount: Double,
    val pin: String,
    val description: String? = null
)

@Serializable
data class DepositRequest(
    val amount: Double,
    val description: String? = null
)

@Serializable
data class WithdrawRequest(
    val amount: Double,
    val pin: String,
    val description: String? = null
)

@Serializable
data class WalletBalanceResponse(
    val balance: Double,
    val currency: String,
    val status: String,
    val accountNumber: String
)

@Serializable
data class WalletLookupResponse(
    val fullName: String? = null,
    val phoneNumberMasked: String
)

@Serializable
data class WalletTransactionResponse(
    val id: String,
    val type: String,
    val status: String,
    val amount: Double,
    val currency: String,
    val description: String? = null,
    val createdAt: String,
    val direction: String,
    val balanceAfter: Double
)

@Serializable
data class RecentRecipientResponse(
    val phoneNumber: String,
    val fullName: String? = null
)

@Serializable
data class SaveRecipientRequest(
    val receiverPhoneNumber: String? = null,
    val receiverAccountNumber: String? = null,
    val nickname: String
)

@Serializable
data class SavedRecipientResponse(
    val id: String,
    val nickname: String,
    val fullName: String? = null,
    val phoneNumberMasked: String,
    val accountNumber: String
)

@Serializable
data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
)
