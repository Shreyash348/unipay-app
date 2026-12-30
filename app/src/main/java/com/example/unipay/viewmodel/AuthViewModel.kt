package com.example.unipay.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unipay.data.model.User
import com.example.unipay.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AuthViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class OtpSent(val target: String) : AuthState()
        object Success : AuthState()
        object NeedProfileCompletion : AuthState()
        data class Error(val message: String) : AuthState()
    }

    suspend fun isUsernameAvailable(username: String): Boolean {
        if (username.isBlank()) return false
        val formattedUsername = if (username.startsWith("@")) username else "@$username"
        return userRepository.getUserByUsername(formattedUsername) == null
    }

    fun startRegistration(name: String, username: String, email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val formattedUsername = if (username.startsWith("@")) username else "@$username"
                if (!isUsernameAvailable(formattedUsername)) {
                    _authState.value = AuthState.Error("Username is already taken.")
                    return@launch
                }

                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    firebaseUser.sendEmailVerification().await()
                    
                    val newUser = User(
                        uid = firebaseUser.uid,
                        name = name,
                        email = email,
                        username = formattedUsername,
                        password = password,
                        balance = 1000.0, // Initial balance for testing
                        walletAddress = "up" + UUID.randomUUID().toString().take(12),
                        isProfileComplete = true
                    )
                    userRepository.createUserProfile(newUser)
                    _authState.value = AuthState.OtpSent(email)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun checkEmailVerificationStatus(silent: Boolean = false) {
        if (!silent) _authState.value = AuthState.Loading
        
        val firebaseUser = auth.currentUser
        firebaseUser?.reload()?.addOnCompleteListener {
            if (firebaseUser?.isEmailVerified == true) {
                _authState.value = AuthState.Success
            } else if (!silent) {
                _authState.value = AuthState.Error("Please verify your email via the link sent to your inbox.")
            }
        }
    }

    fun resendVerificationEmail() {
        auth.currentUser?.sendEmailVerification()
    }

    fun loginWithPassword(identifier: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val user: User? = if (identifier.contains("@") && identifier.indexOf("@") > 0) {
                    userRepository.getUserByEmail(identifier) ?: userRepository.getUserByUsername(identifier)
                } else {
                    val formattedUsername = if (identifier.startsWith("@")) identifier else "@$identifier"
                    userRepository.getUserByUsername(formattedUsername)
                }

                if (user != null && user.password == password) {
                    auth.signInWithEmailAndPassword(user.email, password).await()
                    if (auth.currentUser?.isEmailVerified == true) {
                        _authState.value = AuthState.Success
                    } else {
                        _authState.value = AuthState.OtpSent(user.email)
                    }
                } else {
                    _authState.value = AuthState.Error("Invalid credentials. Please try again.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun completeProfile(name: String) {
        val firebaseUser = auth.currentUser ?: return
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val user = userRepository.getUserById(firebaseUser.uid)
                val updatedUser = (user ?: User(uid = firebaseUser.uid)).copy(
                    name = name,
                    isProfileComplete = true,
                    balance = if (user == null) 1000.0 else user.balance,
                    username = if (user?.username?.isEmpty() == true) "@${name.replace(" ", "").lowercase()}${UUID.randomUUID().toString().take(4)}" else user?.username ?: "",
                    walletAddress = if (user?.walletAddress?.isEmpty() == true) "up" + UUID.randomUUID().toString().take(12) else user?.walletAddress ?: ""
                )
                userRepository.createUserProfile(updatedUser)
                _authState.value = AuthState.Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to complete profile")
            }
        }
    }

    fun signInWithGoogle(idToken: String, displayName: String?, email: String?) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(credential).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    val existingUser = userRepository.getUserById(firebaseUser.uid)
                    if (existingUser == null) {
                        val name = displayName ?: "User"
                        val userEmail = email ?: firebaseUser.email ?: ""
                        val rawName = name.replace(" ", "").lowercase()
                        val uniqueId = (1000..9999).random()
                        
                        val newUser = User(
                            uid = firebaseUser.uid,
                            name = name,
                            email = userEmail,
                            username = "@$rawName$uniqueId",
                            balance = 1000.0, // Initial balance for testing
                            walletAddress = "up" + UUID.randomUUID().toString().take(12),
                            isProfileComplete = true
                        )
                        userRepository.createUserProfile(newUser)
                    }
                    _authState.value = AuthState.Success
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Google Sign-in failed")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
