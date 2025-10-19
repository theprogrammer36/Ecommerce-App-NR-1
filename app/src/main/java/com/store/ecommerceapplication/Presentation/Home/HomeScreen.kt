package com.store.ecommerceapplication.Presentation.Home

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.store.ecommerceapplication.Navigation.Routes
import com.store.ecommerceapplication.Presentation.UserPreferences.UserPreferencesViewModel
import com.store.ecommerceapplication.utils.NotificationManager
import com.store.ecommerceapplication.utils.NotificationPermissionHandler
import com.store.ecommerceapplication.utils.FCMTokenManager
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    userPreferencesViewModel: UserPreferencesViewModel
) {
    val context = LocalContext.current
    val notificationManager = remember { NotificationManager(context) }
    val fcmTokenManager = remember { FCMTokenManager(context) }
    val coroutineScope = rememberCoroutineScope()
    
    // Initialize FCM token
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            val token = fcmTokenManager.getToken()
            token?.let {
                Log.d("HomeScreen", "FCM Token: $it")
            }
        }
    }
    
    // Handle notification permission
    NotificationPermissionHandler(
        onPermissionGranted = {
            // Show welcome notification when permission is granted
            notificationManager.showWelcomeNotification()
        },
        onPermissionDenied = {
            // Handle permission denied case
        }
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "EcoMart",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ) 
                },
                actions = {
                    TextButton(
                        onClick = {
                            // Logout functionality
                            userPreferencesViewModel.setLoggedIn(false)
                            navController.navigate(Routes.LoginScreen) {
                                popUpTo(Routes.HomeScreen) { inclusive = true }
                            }
                        }
                    ) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to EcoMart!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Your eco-friendly shopping destination",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 You're successfully logged in!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Start exploring our sustainable products and make a positive impact on the environment.",
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            navController.navigate(Routes.ProductListScreen)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Browse Products")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Notification Demo Section
                    Text(
                        text = "Notification Demo",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                notificationManager.showProductNotification("iPhone 15 Pro")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Product Alert", fontSize = 12.sp)
                        }
                        
                        OutlinedButton(
                            onClick = {
                                notificationManager.showOfferNotification("25%")
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Offer Alert", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
