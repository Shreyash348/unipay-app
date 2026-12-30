package com.example.unipay.data.model

data class CryptoAsset(
    val id: String = "",
    val symbol: String = "",
    val name: String = "",
    val currentPrice: Double = 0.0,
    val priceChangePercentage24h: Double = 0.0,
    val balance: Double = 0.0,
    val iconUrl: String = ""
)
