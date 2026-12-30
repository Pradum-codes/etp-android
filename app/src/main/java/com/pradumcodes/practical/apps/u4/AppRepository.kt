package com.pradumcodes.practical.apps.u4

import com.pradumcodes.practical.apps.u4.dao.OrderDao
import com.pradumcodes.practical.apps.u4.dao.ProductDao
import com.pradumcodes.practical.apps.u4.model.Order
import com.pradumcodes.practical.apps.u4.model.Product
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val productDao: ProductDao,
    private val orderDao: OrderDao
) {
    val products: Flow<List<Product>> = productDao.viewProducts()
    val orders: Flow<List<Order>> = orderDao.viewOrders()

    suspend fun createProduct(product: Product) {
        productDao.createProduct(product)
    }

    suspend fun createOrder(order: Order) {
        orderDao.createOrder(order)
    }
}
