package com.example.unipay.utils

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * Handles Firebase Email Verification logic.
 */
object EmailSender {
    
    suspend fun sendVerificationEmail(): Boolean {
        return try {
            val user = FirebaseAuth.getInstance().currentUser
            user?.sendEmailVerification()?.await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun isEmailVerified(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser
        user?.reload()?.await()
        return user?.isEmailVerified ?: false
    }
}
