package com.example.unipay.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.unipay.network.ApiService
import com.example.unipay.repository.TransactionRepository
import com.example.unipay.repository.UserRepository

class ViewModelFactory(
    private val application: Application,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    private val apiService: ApiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> 
                AuthViewModel(userRepository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> 
                HomeViewModel(userRepository, transactionRepository) as T
            modelClass.isAssignableFrom(PaymentViewModel::class.java) -> 
                PaymentViewModel(application, userRepository, transactionRepository, apiService) as T
            modelClass.isAssignableFrom(WalletViewModel::class.java) -> 
                WalletViewModel(userRepository, apiService) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
