package com.example.unipay.repository

import com.example.unipay.data.model.CryptoAsset
import com.example.unipay.data.model.User
import com.example.unipay.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : UserRepository {

    override fun getCurrentUser(): Flow<User?> = callbackFlow {
        var firestoreListener: ListenerRegistration? = null

        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            
            firestoreListener?.remove()
            
            if (uid != null) {
                firestoreListener = firestore.collection(Constants.USERS_COLLECTION).document(uid)
                    .addSnapshotListener { snapshot, _ ->
                        val user = snapshot?.toObject(User::class.java)
                        trySend(user)
                    }
            } else {
                trySend(null)
            }
        }

        auth.addAuthStateListener(authListener)

        awaitClose {
            auth.removeAuthStateListener(authListener)
            firestoreListener?.remove()
        }
    }

    override suspend fun getUserById(uid: String): User? {
        return try {
            val snapshot = firestore.collection(Constants.USERS_COLLECTION).document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getUserByEmail(email: String): User? {
        return try {
            val result = firestore.collection(Constants.USERS_COLLECTION)
                .whereEqualTo("email", email)
                .get()
                .await()
            result.documents.firstOrNull()?.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun createUserProfile(user: User) {
        firestore.collection(Constants.USERS_COLLECTION).document(user.uid).set(user).await()
    }

    override suspend fun getUserByUsername(username: String): User? {
        val result = firestore.collection(Constants.USERS_COLLECTION)
            .whereEqualTo("username", username)
            .get()
            .await()
        return result.documents.firstOrNull()?.toObject(User::class.java)
    }

    override suspend fun updateBalance(uid: String, newBalance: Double) {
        firestore.collection(Constants.USERS_COLLECTION).document(uid)
            .update("balance", newBalance)
            .await()
    }

    override fun getCryptoAssets(uid: String): Flow<List<CryptoAsset>> = callbackFlow {
        val listener = firestore.collection(Constants.USERS_COLLECTION).document(uid)
            .collection("crypto_assets")
            .addSnapshotListener { snapshot, _ ->
                val assets = snapshot?.toObjects(CryptoAsset::class.java) ?: emptyList()
                trySend(assets)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateCryptoBalance(uid: String, symbol: String, amount: Double) {
        val assetRef = firestore.collection(Constants.USERS_COLLECTION).document(uid)
            .collection("crypto_assets").document(symbol)
        
        val snapshot = assetRef.get().await()
        if (snapshot.exists()) {
            val currentBalance = snapshot.getDouble("balance") ?: 0.0
            assetRef.update("balance", currentBalance + amount).await()
        } else {
            // Create new asset entry if it doesn't exist
            val newAsset = CryptoAsset(
                id = symbol,
                symbol = symbol,
                name = symbol, // In a real app, fetch name from a list
                balance = amount,
                currentPrice = 0.0 // To be updated by price service
            )
            assetRef.set(newAsset).await()
        }
    }
}
