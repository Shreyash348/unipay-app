package com.example.unipay.data.model

data class User(
    val uid: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val name: String = "",
    val username: String = "", // @username
    val password: String = "", // For phone login
    val walletAddress: String = "",
    val balance: Double = 0.0,
    val currency: String = "INR",
    val isProfileComplete: Boolean = false
)
