package com.example.unipay.network

import kotlinx.coroutines.delay

/**
 * Mock service to simulate blockchain interactions on the Polygon network.
 */
object BlockchainService {
    suspend fun performTransaction(senderAddress: String, receiverAddress: String, amount: Double): String {
        // Simulate network delay
        delay(2000)
        // Simulate transaction hash
        return "0x" + java.util.UUID.randomUUID().toString().replace("-", "")
    }
}
