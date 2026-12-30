package com.pradumcodes.practical.apps.u4.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productList: List<Product>,
    val orderDate: Date = Date(),
)
