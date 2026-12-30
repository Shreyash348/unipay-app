package com.example.unipay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipay.data.model.CryptoAsset
import com.example.unipay.network.ApiService
import com.example.unipay.network.CreateWalletRequest
import com.example.unipay.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class WalletViewModel(
    private val userRepository: UserRepository,
    private val apiService: ApiService
) : ViewModel() {

    private val _cryptoAssets = MutableStateFlow<List<CryptoAsset>>(emptyList())
    val cryptoAssets: StateFlow<List<CryptoAsset>> = _cryptoAssets.asStateFlow()

    private val _walletAddress = MutableStateFlow("")
    val walletAddress: StateFlow<String> = _walletAddress.asStateFlow()

    private val _tokenBalance = MutableStateFlow("0.00")
    val tokenBalance: StateFlow<String> = _tokenBalance.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var walletCreationJob: Job? = null
    private var assetsCollectionJob: Job? = null

    init {
        loadWalletData()
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            userRepository.getCurrentUser().collect { user ->
                user?.let {
                    // Update address if it exists
                    if (it.walletAddress.isNotEmpty()) {
                        _walletAddress.value = it.walletAddress
                    }

                    // 1. Handle Wallet Creation if missing
                    if (it.walletAddress.isEmpty() || !it.walletAddress.startsWith("0x")) {
                        if (walletCreationJob == null || walletCreationJob?.isCompleted == true) {
                            walletCreationJob = viewModelScope.launch {
                                createWeb3Wallet(it.uid)
                            }
                        }
                    } else if (_tokenBalance.value == "0.00") {
                        // 2. Fetch balance if we have an address but no balance yet
                        fetchTokenBalance(it.walletAddress)
                    }

                    // 3. Collect Crypto Assets (Start only once per UID)
                    if (assetsCollectionJob == null || assetsCollectionJob?.isCompleted == true) {
                        assetsCollectionJob = viewModelScope.launch {
                            userRepository.getCryptoAssets(it.uid).collect { assets ->
                                _cryptoAssets.value = assets
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun createWeb3Wallet(uid: String) {
        if (_isLoading.value) return
        _isLoading.value = true
        _error.value = null
        try {
            val idToken = FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()?.token 
                ?: throw Exception("Failed to get authentication token")
                
            val response = apiService.createWallet(CreateWalletRequest(idToken, uid))
            if (response.success) {
                _walletAddress.value = response.walletAddress
                
                // Update Firestore profile
                val currentUser = userRepository.getUserById(uid)
                currentUser?.let {
                    userRepository.createUserProfile(it.copy(walletAddress = response.walletAddress))
                }
                fetchTokenBalance(response.walletAddress)
            } else {
                _error.value = "Wallet creation failed: ${response.walletAddress}" // Backend might send error msg in walletAddress field or similar
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            _error.value = "Failed to create Web3 wallet: ${e.localizedMessage ?: e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    fun fetchTokenBalance(address: String) {
        if (address.isEmpty() || !address.startsWith("0x")) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = apiService.getBalance(address)
                _tokenBalance.value = response.balance
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = "Balance fetch failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exchangeCurrencyToCrypto(amountInUsd: Double, symbol: String, cryptoPrice: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            userRepository.getCurrentUser().collect { user ->
                user?.let {
                    if (it.balance >= amountInUsd) {
                        val cryptoAmount = amountInUsd / cryptoPrice
                        userRepository.updateBalance(it.uid, it.balance - amountInUsd)
                        userRepository.updateCryptoBalance(it.uid, symbol, cryptoAmount)
                    }
                }
                _isLoading.value = false
            }
        }
    }
}
