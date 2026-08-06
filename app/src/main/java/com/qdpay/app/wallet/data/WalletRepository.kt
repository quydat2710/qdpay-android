package com.qdpay.app.wallet.data

import com.qdpay.app.network.WalletApi
import com.qdpay.app.network.unwrap
import com.qdpay.app.network.unwrapUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WalletRepository @Inject constructor(
    private val walletApi: WalletApi
) {
    suspend fun balance(): WalletBalanceResponse = walletApi.balance().unwrap()

    suspend fun transfer(
        receiverPhoneNumber: String?,
        receiverAccountNumber: String?,
        amount: Double,
        pin: String,
        description: String?
    ): WalletTransactionResponse =
        walletApi.transfer(TransferRequest(receiverPhoneNumber, receiverAccountNumber, amount, pin, description)).unwrap()

    suspend fun lookup(phoneNumber: String? = null, accountNumber: String? = null): WalletLookupResponse =
        walletApi.lookup(phoneNumber, accountNumber).unwrap()

    suspend fun deposit(amount: Double, description: String?): WalletTransactionResponse =
        walletApi.deposit(DepositRequest(amount, description)).unwrap()

    suspend fun withdraw(amount: Double, pin: String, description: String?): WalletTransactionResponse =
        walletApi.withdraw(WithdrawRequest(amount, pin, description)).unwrap()

    suspend fun transactions(page: Int, size: Int): PageResponse<WalletTransactionResponse> =
        walletApi.transactions(page, size).unwrap()

    suspend fun recentRecipients(limit: Int = 5): List<RecentRecipientResponse> =
        walletApi.recentRecipients(limit).unwrap()

    suspend fun saveRecipient(
        receiverPhoneNumber: String?,
        receiverAccountNumber: String?,
        nickname: String
    ): SavedRecipientResponse =
        walletApi.saveRecipient(SaveRecipientRequest(receiverPhoneNumber, receiverAccountNumber, nickname)).unwrap()

    suspend fun savedRecipients(): List<SavedRecipientResponse> =
        walletApi.savedRecipients().unwrap()

    suspend fun deleteSavedRecipient(publicId: String) {
        walletApi.deleteSavedRecipient(publicId).unwrapUnit()
    }
}
