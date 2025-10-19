package com.store.ecommerceapplication.domain.repository

import com.store.ecommerceapplication.domain.model.Product
import com.store.ecommerceapplication.domain.util.Result

interface ProductRepository {
    suspend fun getProducts(): Result<List<Product>>
}
