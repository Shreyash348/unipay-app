package com.example.unipay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unipay.data.model.CryptoAsset
import com.example.unipay.viewmodel.HomeViewModel
import com.example.unipay.viewmodel.WalletViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletExchangeScreen(
    viewModel: WalletViewModel,
    homeViewModel: HomeViewModel,
    onBack: () -> Unit
) {
    val user by homeViewModel.currentUser.collectAsState()
    val cryptoAssets by viewModel.cryptoAssets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var amountToExchange by remember { mutableStateOf("") }
    var selectedCrypto by remember { mutableStateOf<CryptoAsset?>(null) }
    
    // Mock prices for demonstration
    val mockPrices = mapOf(
        "BTC" to 95000.0,
        "ETH" to 2800.0,
        "SOL" to 150.0,
        "USDT" to 1.0
    )

    LaunchedEffect(cryptoAssets) {
        if (selectedCrypto == null && cryptoAssets.isNotEmpty()) {
            selectedCrypto = cryptoAssets.first()
        } else if (selectedCrypto == null) {
            // Default if no assets owned yet
            selectedCrypto = CryptoAsset(symbol = "BTC", name = "Bitcoin", currentPrice = mockPrices["BTC"] ?: 0.0)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Crypto Exchange", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFF00050A)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp)
        ) {
            item {
                // Balance Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Available Balance", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                        Text(String.format(Locale.getDefault(), "₹ %,.2f", user?.balance ?: 0.0), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                // Exchange Input Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Text("You Pay", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextField(
                            value = amountToExchange,
                            onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountToExchange = it },
                            placeholder = { Text("0.00", color = Color.White.copy(alpha = 0.2f)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f),
                            textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        )
                        Text("USD", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF00F2FE),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.SwapVert, null, tint = Color.Black, modifier = Modifier.padding(8.dp))
                        }
                    }

                    Text("You Get", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val price = mockPrices[selectedCrypto?.symbol] ?: 1.0
                        val estimatedCrypto = (amountToExchange.toDoubleOrNull() ?: 0.0) / price
                        Text(
                            text = String.format(Locale.getDefault(), "%.6f", estimatedCrypto),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                        
                        Surface(
                            onClick = { /* Show crypto selector */ },
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                selectedCrypto?.symbol ?: "BTC",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Button(
                    onClick = {
                        val amount = amountToExchange.toDoubleOrNull() ?: 0.0
                        val symbol = selectedCrypto?.symbol ?: "BTC"
                        val price = mockPrices[symbol] ?: 1.0
                        viewModel.exchangeCurrencyToCrypto(amount, symbol, price)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00F2FE)),
                    enabled = !isLoading && amountToExchange.isNotEmpty()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Exchange Now", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }

            item {
                Text("Your Assets", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (cryptoAssets.isEmpty()) {
                item {
                    Text("No assets yet. Start trading!", color = Color.White.copy(alpha = 0.3f))
                }
            } else {
                items(cryptoAssets) { asset ->
                    CryptoAssetItem(asset)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun CryptoAssetItem(asset: CryptoAsset) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.03f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(Color(0xFF00F2FE).copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(asset.symbol.take(1), color = Color(0xFF00F2FE), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(asset.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text(asset.symbol, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(String.format(Locale.getDefault(), "%.4f", asset.balance), color = Color.White, fontWeight = FontWeight.Bold)
                Text(String.format(Locale.getDefault(), "≈ $%.2f", asset.balance * asset.currentPrice), color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
            }
        }
    }
}
