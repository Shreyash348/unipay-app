package com.example.unipay.repository

import com.example.unipay.data.model.Transaction
import com.example.unipay.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class TransactionRepositoryImpl(
    private val firestore: FirebaseFirestore
) : TransactionRepository {

    override fun getTransactions(uid: String): Flow<List<Transaction>> = callbackFlow {
        val listener = firestore.collection(Constants.TRANSACTIONS_COLLECTION)
            .whereArrayContains("participants", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { it.toObject(Transaction::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendPayment(transaction: Transaction) {
        val db = firestore
        val batch = db.batch()
        
        val transRef = db.collection(Constants.TRANSACTIONS_COLLECTION).document()
        val participants = listOf(transaction.senderUid, transaction.receiverUid)
        
        val transactionWithDetails = transaction.copy(
            id = transRef.id,
            participants = participants
        )
        
        // 1. Record the transaction
        batch.set(transRef, transactionWithDetails)
        
        // 2. Atomically update balances
        val senderRef = db.collection(Constants.USERS_COLLECTION).document(transaction.senderUid)
        val receiverRef = db.collection(Constants.USERS_COLLECTION).document(transaction.receiverUid)
        
        batch.update(senderRef, "balance", FieldValue.increment(-transaction.amount))
        batch.update(receiverRef, "balance", FieldValue.increment(transaction.amount))
        
        batch.commit().await()
    }
}
