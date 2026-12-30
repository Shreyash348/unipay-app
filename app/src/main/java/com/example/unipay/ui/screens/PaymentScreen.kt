package com.example.unipay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unipay.data.model.User
import com.example.unipay.ui.theme.UniPayGradients
import com.example.unipay.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel,
    recipientUsername: String,
    currentUser: User,
    inrRate: Double,
    onPaymentSuccess: (Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    val recipient by viewModel.recipient.collectAsState()
    val paymentState by viewModel.paymentState.collectAsState()
    val amount = amountText.toDoubleOrNull() ?: 0.0

    LaunchedEffect(recipientUsername) {
        viewModel.resolveUsername(recipientUsername)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Send Money", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { /* Back handled by NavHost */ }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // Recipient Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = Color(0xFF00F2FE).copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    recipientUsername.take(1).uppercase(),
                                    color = Color(0xFF00F2FE),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("To", color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.labelMedium)
                            Text(
                                "@$recipientUsername",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(60.dp))

                // Amount Input
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Enter Amount", color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = "₹",
                            style = TextStyle(fontSize = 56.sp, fontWeight = FontWeight.Black, color = Color.White)
                        )
                        BasicTextField(
                            value = amountText,
                            onValueChange = {
                                if (it.isEmpty() || it.toDoubleOrNull() != null) {
                                    amountText = it
                                }
                            },
                            textStyle = TextStyle(
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Start,
                                color = Color.White
                            ),
                            cursorBrush = SolidColor(Color(0xFF00F2FE)),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.width(IntrinsicSize.Min).padding(start = 12.dp),
                            singleLine = true
                        )
                    }
                    
                    Surface(
                        color = if (amount > currentUser.balance) Color.Red.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = "Balance: ₹${String.format("%,.0f", currentUser.balance)}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = if (amount > currentUser.balance) Color.Red else Color.White.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (paymentState is PaymentViewModel.PaymentState.ProcessingBlockchain) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00F2FE).copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF00F2FE))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "Securing on Polygon...", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = (paymentState as PaymentViewModel.PaymentState.ProcessingBlockchain).txHash, 
                                fontSize = 10.sp, 
                                color = Color.White.copy(alpha = 0.3f),
                                maxLines = 1
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        recipient?.let { viewModel.initiatePayment(currentUser, it, amount) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    enabled = amount > 0 && amount <= currentUser.balance && recipient != null && paymentState !is PaymentViewModel.PaymentState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (amount > 0 && amount <= currentUser.balance && recipient != null && paymentState !is PaymentViewModel.PaymentState.Loading)
                                    UniPayGradients.ButtonGradient
                                else
                                    Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.2f), Color.Gray.copy(alpha = 0.2f)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (paymentState is PaymentViewModel.PaymentState.Loading) {
                            CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                        } else {
                            Text(text = "Pay Securely", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.Black)
                        }
                    }
                }

                if (paymentState is PaymentViewModel.PaymentState.Error) {
                    Text(
                        text = (paymentState as PaymentViewModel.PaymentState.Error).message,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 16.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        LaunchedEffect(paymentState) {
            if (paymentState is PaymentViewModel.PaymentState.Success) {
                onPaymentSuccess(amount)
            }
        }
    }
}
