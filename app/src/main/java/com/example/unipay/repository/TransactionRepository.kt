package com.example.unipay.repository

import com.example.unipay.data.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(uid: String): Flow<List<Transaction>>
    suspend fun sendPayment(transaction: Transaction)
}
