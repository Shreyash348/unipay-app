package com.example.unipay.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unipay.data.model.Transaction
import com.example.unipay.data.model.User
import com.example.unipay.ui.theme.UniPayGradients
import com.example.unipay.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToPayment: (String) -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToCurrency: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-150).dp, y = (-150).dp)
                .background(Color(0xFF00F2FE).copy(alpha = 0.05f), CircleShape)
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.1f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        user?.username?.drop(1)?.take(1)?.uppercase() ?: "U",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Hi, ${user?.username ?: "User"}", 
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    "Wallet Status: Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF00F2FE)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { onNavigateToNotifications() },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                        ) {
                            Icon(Icons.Outlined.Notifications, "Notifications", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    HomeHeader(user)
                    Spacer(modifier = Modifier.height(28.dp))
                }
                
                item {
                    QuickActionsGrid(onNavigateToPayment, onNavigateToScanner, onNavigateToHistory, onNavigateToAnalytics, onNavigateToCurrency)
                    Spacer(modifier = Modifier.height(32.dp))
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        TextButton(onClick = { onNavigateToHistory() }) {
                            Text("See All", color = Color(0xFF00F2FE), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (transactions.isEmpty()) {
                    item {
                        EmptyTransactions()
                    }
                } else {
                    items(transactions.take(5)) { transaction ->
                        ModernTransactionItem(transaction, user?.uid ?: "")
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun HomeHeader(user: User?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .shadow(40.dp, RoundedCornerShape(32.dp), ambientColor = Color(0xFF00F2FE).copy(alpha = 0.5f)),
        shape = RoundedCornerShape(32.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF001F3F)).padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .offset(x = 100.dp, y = (-50).dp)
                    .background(Color(0xFF00F2FE).copy(alpha = 0.1f), CircleShape)
            )

            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "TEST BALANCE",
                        color = Color.White.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFFFD700).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "FAKE",
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            color = Color(0xFFFFD700),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "₹ ${String.format("%,.0f", user?.balance ?: 0.0)}",
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "(Paper Money for Testing)",
                    color = Color(0xFFFFD700).copy(alpha = 0.5f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFF00F2FE).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00F2FE).copy(alpha = 0.3f))
                ) {
                    Text(
                        "${user?.username ?: "..." }",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = Color(0xFF00F2FE),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                modifier = Modifier.align(Alignment.TopEnd),
                color = Color.White.copy(alpha = 0.05f),
                shape = CircleShape
            ) {
                Icon(
                    Icons.Default.Visibility, 
                    null, 
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        }
    }
}

@Composable
fun QuickActionsGrid(
    onNavigateToPayment: (String) -> Unit, 
    onNavigateToScanner: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToCurrency: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickActionItem(Icons.AutoMirrored.Filled.Send, "Send", Color.White.copy(alpha = 0.05f)) { onNavigateToScanner() }
        QuickActionItem(Icons.Default.History, "History", Color.White.copy(alpha = 0.05f)) { onNavigateToHistory() }
        QuickActionItem(Icons.Default.CurrencyExchange, "Forex", Color.White.copy(alpha = 0.05f)) { onNavigateToCurrency() }
        QuickActionItem(Icons.Default.GridView, "Analytics", Color.White.copy(alpha = 0.05f)) { onNavigateToAnalytics() }
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(20.dp),
            color = color,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon, 
                    contentDescription = label, 
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            label, 
            style = MaterialTheme.typography.labelSmall, 
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun ModernTransactionItem(transaction: Transaction, currentUid: String) {
    val isIncoming = transaction.receiverUid == currentUid
    val otherUser = if (isIncoming) transaction.senderUsername else transaction.receiverUsername
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.03f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.05f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        otherUser.drop(1).take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = otherUser,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(transaction.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.3f)
                )
            }
            
            Text(
                text = "${if (isIncoming) "+" else "-"} ₹${String.format("%,.0f", transaction.amount)}",
                fontWeight = FontWeight.Black,
                color = if (isIncoming) Color(0xFF00F2FE) else Color.White,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun EmptyTransactions() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.History, null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.1f))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No Activity Yet", fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.2f))
    }
}
