package com.example.unipay.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipay.data.model.Transaction
import com.example.unipay.data.model.User
import com.example.unipay.network.ApiService
import com.example.unipay.network.PaymentRequest
import com.example.unipay.repository.TransactionRepository
import com.example.unipay.repository.UserRepository
import com.example.unipay.utils.NotificationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(
    application: Application,
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    private val apiService: ApiService
) : AndroidViewModel(application) {

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState

    private val _recipient = MutableStateFlow<User?>(null)
    val recipient: StateFlow<User?> = _recipient

    sealed class PaymentState {
        object Idle : PaymentState()
        object Loading : PaymentState()
        data class ProcessingBlockchain(val txHash: String = "") : PaymentState()
        object Success : PaymentState()
        data class Error(val message: String) : PaymentState()
    }

    fun resolveUsername(username: String) {
        val cleanUsername = if (username.startsWith("@")) username else "@$username"
        viewModelScope.launch {
            try {
                val user = userRepository.getUserByUsername(cleanUsername)
                _recipient.value = user
                if (user == null) {
                    _paymentState.value = PaymentState.Error("User $cleanUsername not found")
                }
            } catch (e: Exception) {
                _paymentState.value = PaymentState.Error("Failed to resolve user")
            }
        }
    }

    fun initiatePayment(sender: User, receiver: User, amount: Double) {
        if (amount <= 0) {
            _paymentState.value = PaymentState.Error("Please enter a valid amount")
            return
        }
        if (sender.balance < amount) {
            _paymentState.value = PaymentState.Error("Insufficient balance in your account")
            return
        }
        if (sender.uid == receiver.uid) {
            _paymentState.value = PaymentState.Error("You cannot send money to yourself")
            return
        }

        viewModelScope.launch {
            _paymentState.value = PaymentState.Loading
            try {
                val transaction = Transaction(
                    senderUid = sender.uid,
                    senderUsername = sender.username,
                    receiverUid = receiver.uid,
                    receiverUsername = receiver.username,
                    amount = amount,
                    timestamp = System.currentTimeMillis(),
                    status = "SUCCESS",
                    type = "PAYMENT",
                    currency = "INR",
                    participants = listOf(sender.uid, receiver.uid)
                )
                
                // This call performs the atomic balance update in Firestore
                transactionRepository.sendPayment(transaction)

                // Optional blockchain logging
                try {
                    apiService.executePayment(
                        PaymentRequest(
                            toHandle = receiver.username,
                            toAddress = receiver.walletAddress,
                            amount = amount
                        )
                    )
                } catch (e: Exception) {
                    // Non-critical for the internal balance logic
                }

                NotificationUtils.showPaymentNotification(
                    getApplication(),
                    "Payment Successful",
                    "Sent ₹$amount to ${receiver.username}"
                )
                
                _paymentState.value = PaymentState.Success

            } catch (e: Exception) {
                _paymentState.value = PaymentState.Error(e.message ?: "Transaction failed. Please try again.")
            }
        }
    }
    
    fun resetState() {
        _paymentState.value = PaymentState.Idle
        _recipient.value = null
    }
}
