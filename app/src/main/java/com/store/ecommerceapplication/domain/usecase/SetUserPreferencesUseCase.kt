package com.store.ecommerceapplication.domain.usecase

import com.store.ecommerceapplication.domain.repository.UserPreferencesRepository

class SetUserPreferencesUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    
    suspend fun setFirstTimeLogin(isFirstTime: Boolean) {
        userPreferencesRepository.setFirstTimeLogin(isFirstTime)
    }
    
    suspend fun setLoggedIn(isLoggedIn: Boolean) {
        userPreferencesRepository.setLoggedIn(isLoggedIn)
    }
}
