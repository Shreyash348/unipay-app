package com.example.unipay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unipay.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(viewModel: HomeViewModel, onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val transactions by viewModel.transactions.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    
    val income = transactions.filter { it.receiverUid == user?.uid }.sumOf { it.amount }
    val expenses = transactions.filter { it.senderUid == user?.uid }.sumOf { it.amount }
    val totalSpending = expenses

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Spending Analytics", fontWeight = FontWeight.Black, color = Color.White) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Monthly Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color.White.copy(alpha = 0.05f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Total Expenses", color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                    Text("₹ ${String.format("%,.0f", expenses)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AnalyticsSummaryItem("Income", "₹ ${String.format("%,.0f", income)}", Icons.Default.ArrowDownward, Color(0xFF00F2FE))
                        AnalyticsSummaryItem("Expenses", "₹ ${String.format("%,.0f", expenses)}", Icons.Default.ArrowUpward, Color(0xFFFF4B2B))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Activity Insights", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No transaction data yet", color = Color.White.copy(alpha = 0.3f))
                }
            } else {
                // Mock categories for now as we don't have category field in Transaction model
                CategoryItem("Transfers", "₹ ${String.format("%,.0f", expenses)}", 1.0f, Color(0xFF00F2FE))
                CategoryItem("Received", "₹ ${String.format("%,.0f", income)}", 1.0f, Color(0xFF4FACFE))
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun AnalyticsSummaryItem(label: String, amount: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.labelSmall)
            Text(amount, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CategoryItem(name: String, amount: String, progress: Float, color: Color) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
            Text(amount, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.Transparent,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}
