package com.example.unipay.di

import com.example.unipay.network.ApiService
import com.example.unipay.repository.TransactionRepository
import com.example.unipay.repository.TransactionRepositoryImpl
import com.example.unipay.repository.UserRepository
import com.example.unipay.repository.UserRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // Change this to your local IP or deployed backend URL
    private const val BASE_URL = "http://10.0.2.2:3000/" 

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val userRepository: UserRepository by lazy {
        UserRepositoryImpl(auth, firestore)
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepositoryImpl(firestore)
    }
}
