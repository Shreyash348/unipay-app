package com.example.unipay.repository

import com.example.unipay.data.model.CryptoAsset
import com.example.unipay.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getCurrentUser(): Flow<User?>
    suspend fun getUserById(uid: String): User?
    suspend fun getUserByEmail(email: String): User?
    suspend fun createUserProfile(user: User)
    suspend fun getUserByUsername(username: String): User?
    suspend fun updateBalance(uid: String, newBalance: Double)
    
    // Wallet & Crypto
    fun getCryptoAssets(uid: String): Flow<List<CryptoAsset>>
    suspend fun updateCryptoBalance(uid: String, symbol: String, amount: Double)
}
