package com.example.unipay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipay.network.CurrencyService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CurrencyViewModel : ViewModel() {
    private val _inrRate = MutableStateFlow(83.0) // Mock initial rate
    val inrRate: StateFlow<Double> = _inrRate

    private val service: CurrencyService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.exchangerate-api.com/v4/latest/") // Example API
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CurrencyService::class.java)
    }

    fun fetchRates() {
        viewModelScope.launch {
            try {
                val response = service.getExchangeRates("USD", "INR")
                response.rates["INR"]?.let {
                    _inrRate.value = it
                }
            } catch (e: Exception) {
                // Keep default on error
            }
        }
    }
    
    init {
        fetchRates()
    }
}
