package com.pradumcodes.practical.apps.u4

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pradumcodes.practical.apps.u4.model.Order
import com.pradumcodes.practical.apps.u4.model.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.products.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val orders: StateFlow<List<Order>> = repository.orders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addProduct(name: String, price: Long, quantity: Int) {
        if (name.isBlank() || price <= 0 || quantity <= 0) return
        viewModelScope.launch {
            repository.createProduct(
                Product(name = name, price = price, quantity = quantity)
            )
        }
    }

    fun createOrder(selectedProducts: List<Product>) {
        if (selectedProducts.isEmpty()) return
        viewModelScope.launch {
            repository.createOrder(
                Order(productList = selectedProducts)
            )
        }
    }
}

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
