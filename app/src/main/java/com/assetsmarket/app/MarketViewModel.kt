package com.assetsmarket.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assetsmarket.app.data.MarketState
import com.assetsmarket.app.data.Product
import com.assetsmarket.app.data.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MarketViewModel : ViewModel() {

    private val repository = ProductRepository()
    private val pageSize = 12

    private val _state = MutableStateFlow(
        MarketState(products = repository.seedProducts)
    )
    val state: StateFlow<MarketState> = _state.asStateFlow()

    private var remotePage = 0
    private var isLoadingPage = false
    private var remoteEnabled = true

    init {
        viewModelScope.launch {
            loadNextPage()
        }
    }

    fun search(value: String) {
        _state.update { it.copy(query = value) }
    }

    fun selectCategory(value: String) {
        _state.update { it.copy(category = value) }
    }

    fun navigate(screen: String) {
        _state.update {
            it.copy(screen = screen, selectedProduct = null, error = null)
        }
    }

    fun openProduct(product: Product) {
        _state.update {
            it.copy(screen = "details", selectedProduct = product)
        }
    }

    fun toggleFavorite(product: Product) {
        _state.update { current ->
            val favorites = if (product.id in current.favorites) {
                current.favorites - product.id
            } else {
                current.favorites + product.id
            }
            current.copy(favorites = favorites)
        }
    }

    fun toggleCart(product: Product) {
        _state.update { current ->
            val cart = if (product.id in current.cart) {
                current.cart - product.id
            } else {
                current.cart + product.id
            }
            current.copy(cart = cart)
        }
    }

    fun loadNextPage() {
        if (isLoadingPage) return

        isLoadingPage = true
        _state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                if (remoteEnabled) {
                    val remoteProducts = repository.fetchPage(remotePage, pageSize)
                    if (remoteProducts.isNotEmpty()) {
                        remotePage += 1
                        _state.update { current ->
                            val merged = (current.products + remoteProducts)
                                .distinctBy(Product::id)
                            current.copy(products = merged, isLoading = false)
                        }
                        return@launch
                    }
                    remoteEnabled = false
                }

                val currentCount = _state.value.products.size
                val seedPage = currentCount / pageSize
                val generated = repository.seedProducts.mapIndexed { index, product ->
                    product.copy(
                        id = "local-${seedPage}-${index}",
                        title = "${product.title} · إصدار ${seedPage + 1}"
                    )
                }

                _state.update { current ->
                    current.copy(
                        products = current.products + generated,
                        isLoading = false
                    )
                }
            } catch (_: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "تعذر تحميل الصفحة. تحقق من اتصال الإنترنت."
                    )
                }
            } finally {
                isLoadingPage = false
            }
        }
    }
}
