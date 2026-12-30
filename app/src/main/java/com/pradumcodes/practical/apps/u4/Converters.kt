package com.pradumcodes.practical.apps.u4

import androidx.room.TypeConverter
import com.pradumcodes.practical.apps.u4.model.Product
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromProductList(products: List<Product>?): String {
        if (products.isNullOrEmpty()) return ""
        return products.joinToString(";") { "${it.name}:${it.price}:${it.quantity}" }
    }

    @TypeConverter
    fun toProductList(data: String?): List<Product> {
        if (data.isNullOrBlank()) return emptyList()
        return data.split(";").mapNotNull { item ->
            val parts = item.split(":")
            if (parts.size >= 3) {
                Product(
                    name = parts[0],
                    price = parts[1].toLongOrNull() ?: 0L,
                    quantity = parts[2].toIntOrNull() ?: 1
                )
            } else null
        }
    }
}
