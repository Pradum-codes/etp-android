package com.pradumcodes.practical.apps.u4.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.pradumcodes.practical.apps.u4.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert
    suspend fun createOrder(order: Order)

    @Query("SELECT * FROM `Order` ORDER BY id DESC")
    fun viewOrders(): Flow<List<Order>>
}
