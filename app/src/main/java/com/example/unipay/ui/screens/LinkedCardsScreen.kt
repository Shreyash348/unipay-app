package com.example.unipay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unipay.ui.theme.UniPayGradients

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkedCardsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Linked Cards", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(24.dp)
        ) {
            item {
                CreditCardItem("SBI Bank", "**** **** **** 4582", "05/28", Color(0xFF1A73E8))
                Spacer(modifier = Modifier.height(20.dp))
            }
            item {
                CreditCardItem("HDFC Bank", "**** **** **** 1102", "12/26", Color(0xFF202124))
                Spacer(modifier = Modifier.height(32.dp))
            }
            item {
                Button(
                    onClick = { /* Add Card Logic */ },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Add New Card", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CreditCardItem(bankName: String, cardNumber: String, expiry: String, color: Color) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(28.dp),
        color = color,
        shadowElevation = 12.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text(bankName, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Icon(Icons.Default.CreditCard, null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(40.dp))
            }
            
            Text(
                cardNumber,
                modifier = Modifier.align(Alignment.CenterStart),
                color = Color.White,
                fontSize = 22.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium
            )
            
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("EXPIRY", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                    Text(expiry, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(20.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("VISA", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}
