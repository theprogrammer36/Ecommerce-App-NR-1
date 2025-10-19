package com.store.ecommerceapplication.Presentation.Auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.store.ecommerceapplication.domain.usecase.GoogleSignInUseCase
import com.store.ecommerceapplication.domain.usecase.LoginUseCase
import com.store.ecommerceapplication.domain.usecase.SignupUseCase
import com.store.ecommerceapplication.domain.usecase.SetUserPreferencesUseCase
import com.store.ecommerceapplication.domain.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val setUserPreferencesUseCase: SetUserPreferencesUseCase
) : ViewModel() {

    private val _authState = MutableStateFlow<Result<String>>(Result.Idle)
    val authState = _authState.asStateFlow()

    fun login(email: String, password: String) {
        _authState.value = Result.Loading
        viewModelScope.launch {
            try {
                val result = loginUseCase(email, password)
                _authState.value = result
                if (result is Result.Success) {
                    // Mark as logged in and not first time anymore
                    setUserPreferencesUseCase.setLoggedIn(true)
                    setUserPreferencesUseCase.setFirstTimeLogin(false)
                }
            } catch (e: Exception) {
                _authState.value = Result.Failure(e.message ?: "Login failed")
            }
        }
    }

    fun signup(email: String, password: String) {
        _authState.value = Result.Loading
        viewModelScope.launch {
            try {
                val result = signupUseCase(email, password)
                _authState.value = result
                if (result is Result.Success) {

                }
            } catch (e: Exception) {
                _authState.value = Result.Failure(e.message ?: "Signup failed")
            }
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        Log.d("AuthViewModel", "Starting Google sign-in for: ${account.email}")
        _authState.value = Result.Loading
        viewModelScope.launch {
            try {
                Log.d("AuthViewModel", "Calling googleSignInUseCase")
                val result = googleSignInUseCase(account)
                Log.d("AuthViewModel", "GoogleSignInUseCase result: $result")
                _authState.value = result
                if (result is Result.Success) {
                    Log.d("AuthViewModel", "Google sign-in successful, updating preferences")
                    // Mark as logged in and not first time anymore
                    setUserPreferencesUseCase.setLoggedIn(true)
                    setUserPreferencesUseCase.setFirstTimeLogin(false)
                } else if (result is Result.Failure) {
                    Log.e("AuthViewModel", "Google sign-in failed: ${result.message}")
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Exception in Google sign-in: ${e.message}", e)
                _authState.value = Result.Failure(e.message ?: "Google sign-in failed")
            }
        }
    }
}