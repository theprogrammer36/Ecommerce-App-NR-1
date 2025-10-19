package com.store.ecommerceapplication.Navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.google.firebase.auth.FirebaseAuth
import com.store.ecommerceapplication.Presentation.Auth.AuthViewModel
import com.store.ecommerceapplication.Presentation.Auth.ForgotPasswordScreen
import com.store.ecommerceapplication.Presentation.Auth.LoginScreen
import com.store.ecommerceapplication.Presentation.Auth.SignupScreen
import com.store.ecommerceapplication.Presentation.Home.HomeScreen
import com.store.ecommerceapplication.Presentation.OnboardingScreen.FristInterScreen
import com.store.ecommerceapplication.Presentation.OnboardingScreen.SecondInterScreen
import com.store.ecommerceapplication.Presentation.OnboardingScreen.ThirdInterScreen
import com.store.ecommerceapplication.Presentation.Products.ProductDetailScreen
import com.store.ecommerceapplication.Presentation.Products.ProductListScreen
import com.store.ecommerceapplication.Presentation.Products.ProductViewModel
import com.store.ecommerceapplication.Presentation.Splash.SplashScreen
import com.store.ecommerceapplication.Presentation.UserPreferences.UserPreferencesViewModel
import com.store.ecommerceapplication.data.local.UserPreferencesDataStore
import com.store.ecommerceapplication.data.remote.NetworkModule
import com.store.ecommerceapplication.data.repositoryimpl.AuthRepositoryImpl
import com.store.ecommerceapplication.data.repositoryimpl.ProductRepositoryImpl
import com.store.ecommerceapplication.data.repositoryimpl.UserPreferencesRepositoryImpl
import com.store.ecommerceapplication.domain.usecase.GetProductsUseCase
import com.store.ecommerceapplication.domain.usecase.GetUserPreferencesUseCase
import com.store.ecommerceapplication.domain.usecase.GoogleSignInUseCase
import com.store.ecommerceapplication.domain.usecase.LoginUseCase
import com.store.ecommerceapplication.domain.usecase.SetUserPreferencesUseCase
import com.store.ecommerceapplication.domain.usecase.SignupUseCase

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Create dependencies ONCE
    val userPreferencesDataStore = remember { UserPreferencesDataStore(context) }
    val userPreferencesRepo = remember { UserPreferencesRepositoryImpl(userPreferencesDataStore) }
    val getUserPreferencesUseCase = remember { GetUserPreferencesUseCase(userPreferencesRepo) }
    val setUserPreferencesUseCase = remember { SetUserPreferencesUseCase(userPreferencesRepo) }
    val userPreferencesViewModel = remember { UserPreferencesViewModel(getUserPreferencesUseCase, setUserPreferencesUseCase) }
    
    val authRepo = remember { AuthRepositoryImpl(FirebaseAuth.getInstance()) }
    val loginUseCase = remember { LoginUseCase(authRepo) }
    val signupUseCase = remember { SignupUseCase(authRepo) }
    val googleSignInUseCase = remember { GoogleSignInUseCase(authRepo) }
    val authViewModel = remember { AuthViewModel(loginUseCase, signupUseCase, googleSignInUseCase, setUserPreferencesUseCase) }
    
    // Product dependencies
    val productRepo = remember { ProductRepositoryImpl(NetworkModule.productApiService) }
    val getProductsUseCase = remember { GetProductsUseCase(productRepo) }
    val productViewModel = remember { ProductViewModel(getProductsUseCase) }

    // Observe user preferences state
    val userPreferencesState by userPreferencesViewModel.state.collectAsState()

    NavHost(navController = navController, startDestination = Routes.SplashScreen) {
        composable<Routes.LoginScreen> {
            LoginScreen(navController, authViewModel)
        }

        composable<Routes.SignUpScreen> {
            SignupScreen(navController, authViewModel)
        }

        composable<Routes.ForgetPasswordScreen> {
            ForgotPasswordScreen(navController)
        }

        composable<Routes.OnboardingScreen1> {
            FristInterScreen(navController)
        }

        composable<Routes.OnboardingScreen2> {
            SecondInterScreen(navController)
        }

        composable<Routes.OnboardingScreen3> {
            ThirdInterScreen(navController)
        }
        
        composable<Routes.HomeScreen> {
            HomeScreen(navController, userPreferencesViewModel)
        }
        
        composable<Routes.ProductListScreen> {
            ProductListScreen(navController, productViewModel)
        }
        
        composable<Routes.ProductDetailScreen> { backStackEntry ->
            val args = backStackEntry.toRoute<Routes.ProductDetailScreen>()
            ProductDetailScreen(
                navController = navController,
                productViewModel = productViewModel,
                productId = args.productId
            )
        }
        
        composable<Routes.SplashScreen> {
            SplashScreen()
        }
    }
    
    // Handle navigation based on user preferences state
    LaunchedEffect(userPreferencesState.isLoading, userPreferencesState.isLoggedIn, userPreferencesState.isFirstTimeLogin) {
        if (!userPreferencesState.isLoading) {
            val destination = when {
                userPreferencesState.isLoggedIn -> Routes.HomeScreen
                userPreferencesState.isFirstTimeLogin -> Routes.OnboardingScreen1
                else -> Routes.LoginScreen
            }
            
            navController.navigate(destination) {
                popUpTo(Routes.SplashScreen) { inclusive = true }
            }
        }
    }
}