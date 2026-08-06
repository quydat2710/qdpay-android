package com.qdpay.app.network

import com.qdpay.app.wallet.data.DepositRequest
import com.qdpay.app.wallet.data.PageResponse
import com.qdpay.app.wallet.data.RecentRecipientResponse
import com.qdpay.app.wallet.data.SaveRecipientRequest
import com.qdpay.app.wallet.data.SavedRecipientResponse
import com.qdpay.app.wallet.data.TransferRequest
import com.qdpay.app.wallet.data.WalletBalanceResponse
import com.qdpay.app.wallet.data.WalletLookupResponse
import com.qdpay.app.wallet.data.WalletTransactionResponse
import com.qdpay.app.wallet.data.WithdrawRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface WalletApi {

    @POST("api/v1/wallet/transfer")
    suspend fun transfer(@Body request: TransferRequest): ApiResponse<WalletTransactionResponse>

    @POST("api/v1/wallet/deposit")
    suspend fun deposit(@Body request: DepositRequest): ApiResponse<WalletTransactionResponse>

    @POST("api/v1/wallet/withdraw")
    suspend fun withdraw(@Body request: WithdrawRequest): ApiResponse<WalletTransactionResponse>

    @GET("api/v1/wallet/balance")
    suspend fun balance(): ApiResponse<WalletBalanceResponse>

    @GET("api/v1/wallet/lookup")
    suspend fun lookup(
        @Query("phoneNumber") phoneNumber: String?,
        @Query("accountNumber") accountNumber: String?
    ): ApiResponse<WalletLookupResponse>

    @GET("api/v1/wallet/transactions")
    suspend fun transactions(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): ApiResponse<PageResponse<WalletTransactionResponse>>

    @GET("api/v1/wallet/recent-recipients")
    suspend fun recentRecipients(@Query("limit") limit: Int): ApiResponse<List<RecentRecipientResponse>>

    @POST("api/v1/wallet/saved-recipients")
    suspend fun saveRecipient(@Body request: SaveRecipientRequest): ApiResponse<SavedRecipientResponse>

    @GET("api/v1/wallet/saved-recipients")
    suspend fun savedRecipients(): ApiResponse<List<SavedRecipientResponse>>

    @DELETE("api/v1/wallet/saved-recipients/{publicId}")
    suspend fun deleteSavedRecipient(@Path("publicId") publicId: String): ApiResponse<Unit?>
}
