package com.example.unipay.data.model

data class Transaction(
    val id: String = "",
    val senderUid: String = "",
    val senderUsername: String = "",
    val receiverUid: String = "",
    val receiverUsername: String = "",
    val amount: Double = 0.0,
    val currency: String = "INR",
    val status: String = "SUCCESS", // SUCCESS, PENDING, FAILED
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "PAYMENT", // PAYMENT, DEPOSIT, WITHDRAW
    val participants: List<String> = emptyList()
)
