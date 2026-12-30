package com.example.unipay.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    // Standard Payment (INR/Internal)
    @POST("api/send")
    suspend fun executePayment(@Body request: PaymentRequest): PaymentResponse

    // Web3 Wallet Management
    @POST("api/create-wallet")
    suspend fun createWallet(@Body request: CreateWalletRequest): WalletResponse

    // Fetch Token Balance (USDC/ETH/POL)
    @GET("api/balance/{address}")
    suspend fun getBalance(@Path("address") address: String): BalanceResponse
}

data class PaymentRequest(
    val toHandle: String? = null,
    val toAddress: String? = null,
    val amount: Double
)

data class PaymentResponse(
    val success: Boolean,
    val txHash: String?,
    val error: String?,
    val status: String?
)

data class CreateWalletRequest(
    val idToken: String,
    val uid: String
)

data class WalletResponse(
    val walletAddress: String,
    val success: Boolean = true
)

data class BalanceResponse(
    val balance: String,
    val symbol: String = "USDC",
    val address: String? = null
)
