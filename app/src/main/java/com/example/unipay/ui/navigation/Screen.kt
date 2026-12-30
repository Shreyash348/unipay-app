package com.example.unipay.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object Login : Screen("login")
    object Register : Screen("register")
    object CompleteProfile : Screen("complete_profile")
    object OTP : Screen("otp/{email}") {
        fun createRoute(email: String) = "otp/$email"
    }
    
    // Bottom Nav Screens
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Wallet : Screen("wallet_details", "Wallet", Icons.Default.Wallet)
    object History : Screen("history", "History", Icons.Default.History)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    
    object Payment : Screen("payment/{username}") {
        fun createRoute(username: String) = "payment/$username"
    }
    
    object CryptoPayment : Screen("crypto_payment/{address}") {
        fun createRoute(address: String) = "crypto_payment/$address"
    }

    object Scanner : Screen("scanner")
    object Analytics : Screen("analytics")
    object CurrencyConverter : Screen("currency_converter")
    object LinkedCards : Screen("linked_cards")
    object WalletSettings : Screen("wallet_settings")
    object Privacy : Screen("privacy")
    object Notifications : Screen("notifications")
    object WalletExchange : Screen("wallet_exchange")
}
