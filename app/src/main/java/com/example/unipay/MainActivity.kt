package com.example.unipay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Wallet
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.unipay.network.ApiService
import com.example.unipay.repository.TransactionRepositoryImpl
import com.example.unipay.repository.UserRepositoryImpl
import com.example.unipay.ui.navigation.Screen
import com.example.unipay.ui.screens.*
import com.example.unipay.ui.theme.UniPayGradients
import com.example.unipay.ui.theme.UniPayTheme
import com.example.unipay.viewmodel.AuthViewModel
import com.example.unipay.viewmodel.HomeViewModel
import com.example.unipay.viewmodel.PaymentViewModel
import com.example.unipay.viewmodel.WalletViewModel
import com.example.unipay.viewmodel.ViewModelFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val auth = FirebaseAuth.getInstance()
        val firestore = FirebaseFirestore.getInstance()
        val userRepository = UserRepositoryImpl(auth, firestore)
        val transactionRepository = TransactionRepositoryImpl(firestore)
        
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.51.164.165:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val apiService = retrofit.create(ApiService::class.java)

        val factory = ViewModelFactory(application, userRepository, transactionRepository, apiService)

        setContent {
            UniPayTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val homeViewModel: HomeViewModel = viewModel(factory = factory)
                val walletViewModel: WalletViewModel = viewModel(factory = factory)
                val paymentViewModel: PaymentViewModel = viewModel(factory = factory)

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val bottomBarScreens = listOf(Screen.Home, Screen.Wallet, Screen.History, Screen.Profile)
                val showBottomBar = currentDestination?.route in (bottomBarScreens.map { it.route } + Screen.Scanner.route)

                var showQRDialog by remember { mutableStateOf(false) }
                val currentUser by homeViewModel.currentUser.collectAsState()

                // Effect to handle logout/login navigation
                LaunchedEffect(currentUser) {
                    if (currentUser == null && currentDestination?.route !in listOf(Screen.Login.route, Screen.Register.route, Screen.OTP.route)) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                if (showQRDialog && currentUser != null) {
                    val qrContent = "unipay://pay?username=${currentUser?.username}"
                    QRCodeDialog(address = qrContent) { showQRDialog = false }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            ProfessionalBottomBar(
                                navController = navController,
                                currentDestination = currentDestination,
                                onScannerClick = { navController.navigate(Screen.Scanner.route) }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = if (auth.currentUser != null) Screen.Home.route else Screen.Login.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = { navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                } },
                                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                            )
                        }
                        composable(Screen.Register.route) {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onBack = { navController.popBackStack() },
                                onCodeSent = { target, email -> 
                                    navController.navigate(Screen.OTP.createRoute(email))
                                }
                            )
                        }
                        composable(Screen.OTP.route) { backStackEntry ->
                            val email = backStackEntry.arguments?.getString("email") ?: ""
                            OtpScreen(
                                viewModel = authViewModel,
                                verificationId = "",
                                email = email,
                                onBack = { navController.popBackStack() },
                                onSuccess = { 
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.Home.route) {
                            HomeScreen(
                                viewModel = homeViewModel,
                                onNavigateToPayment = { username -> navController.navigate(Screen.Payment.createRoute(username)) },
                                onNavigateToScanner = { navController.navigate(Screen.Scanner.route) },
                                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                                onNavigateToCurrency = { navController.navigate(Screen.WalletExchange.route) },
                                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) }
                            )
                        }
                        composable(Screen.Wallet.route) {
                            WalletScreen(viewModel = walletViewModel)
                        }
                        composable(Screen.Scanner.route) {
                            ScannerScreen(
                                onBack = { navController.popBackStack() },
                                onScanResult = { result ->
                                    if (result.startsWith("0x") || result.contains("address=")) {
                                        val address = if (result.contains("address=")) result.substringAfter("address=") else result
                                        navController.navigate(Screen.CryptoPayment.createRoute(address)) {
                                            popUpTo(Screen.Scanner.route) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(Screen.Payment.createRoute(result)) {
                                            popUpTo(Screen.Scanner.route) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                        composable(Screen.Payment.route) { backStackEntry ->
                            val username = backStackEntry.arguments?.getString("username") ?: ""
                            val currentUserState by homeViewModel.currentUser.collectAsState()
                            
                            currentUserState?.let { user ->
                                PaymentScreen(
                                    viewModel = paymentViewModel,
                                    recipientUsername = username,
                                    currentUser = user,
                                    inrRate = 83.0,
                                    onPaymentSuccess = { amount -> 
                                        navController.navigate("payment_success/$amount/$username") 
                                    }
                                )
                            }
                        }
                        composable(
                            route = Screen.CryptoPayment.route,
                            arguments = listOf(navArgument("address") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val address = backStackEntry.arguments?.getString("address") ?: ""
                            CryptoPaymentScreen(
                                viewModel = walletViewModel,
                                recipientAddress = address,
                                onBack = { navController.popBackStack() },
                                onSuccess = { amount ->
                                    navController.navigate("payment_success/$amount/$address")
                                }
                            )
                        }
                        composable(
                            route = "payment_success/{amount}/{recipient}",
                            arguments = listOf(
                                navArgument("amount") { type = NavType.StringType },
                                navArgument("recipient") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
                            val recipient = backStackEntry.arguments?.getString("recipient") ?: ""
                            PaymentSuccessScreen(
                                amount = amount,
                                recipient = recipient,
                                onDone = { navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                } }
                            )
                        }
                        composable(Screen.History.route) {
                            HistoryScreen(
                                viewModel = homeViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                user = currentUser,
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onShowQR = { showQRDialog = true },
                                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                                onNavigateToCards = { /* Implementation for Cards if needed */ },
                                onNavigateToSettings = { /* Implementation for Settings if needed */ },
                                onNavigateToPrivacy = { /* Implementation for Privacy if needed */ }
                            )
                        }
                        composable(Screen.Analytics.route) {
                             AnalyticsScreen(viewModel = homeViewModel, onBack = { navController.popBackStack() })
                        }
                        composable(Screen.WalletExchange.route) {
                             WalletExchangeScreen(
                                 viewModel = walletViewModel,
                                 homeViewModel = homeViewModel,
                                 onBack = { navController.popBackStack() }
                             )
                        }
                        composable(Screen.Notifications.route) {
                            NotificationsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalBottomBar(
    navController: androidx.navigation.NavHostController,
    currentDestination: androidx.navigation.NavDestination?,
    onScannerClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Background with curve or simple elevated surface
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        screen = Screen.Home,
                        currentDestination = currentDestination,
                        icon = Icons.Default.Home,
                        label = "Home"
                    ) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }

                    BottomNavItem(
                        screen = Screen.Wallet,
                        currentDestination = currentDestination,
                        icon = Icons.Default.Wallet,
                        label = "Wallet"
                    ) {
                        navController.navigate(Screen.Wallet.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }

                    Spacer(modifier = Modifier.width(60.dp)) // Space for FAB

                    BottomNavItem(
                        screen = Screen.History,
                        currentDestination = currentDestination,
                        icon = Icons.Default.History,
                        label = "History"
                    ) {
                        navController.navigate(Screen.History.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }

                    BottomNavItem(
                        screen = Screen.Profile,
                        currentDestination = currentDestination,
                        icon = Icons.Default.Person,
                        label = "Profile"
                    ) {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }

            // Floating QR Scanner Button
            Box(
                modifier = Modifier
                    .offset(y = (-25).dp)
                    .size(64.dp)
                    .shadow(12.dp, CircleShape)
                    .background(UniPayGradients.ButtonGradient, CircleShape)
                    .clickable { onScannerClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Scan QR",
                    tint = Color.Black,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    screen: Screen,
    currentDestination: androidx.navigation.NavDestination?,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
    val contentColor = if (selected) MaterialTheme.colorScheme.primary else Color.Gray

    Column(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = contentColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
