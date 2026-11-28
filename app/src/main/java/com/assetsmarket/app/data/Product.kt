package com.assetsmarket.app.data

data class Product(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val downloads: Int,
    val icon: String,
    val accent: Long
)

data class MarketState(
    val products: List<Product> = emptyList(),
    val query: String = "",
    val category: String = "الكل",
    val favorites: Set<String> = emptySet(),
    val cart: Set<String> = emptySet(),
    val screen: String = "home",
    val selectedProduct: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
