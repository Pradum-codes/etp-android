package com.pradumcodes.practical.apps.u4

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pradumcodes.practical.apps.u4.dao.OrderDao
import com.pradumcodes.practical.apps.u4.dao.ProductDao
import com.pradumcodes.practical.apps.u4.model.Order
import com.pradumcodes.practical.apps.u4.model.Product

@Database(
    entities = [Product::class, Order::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
}

@Composable
fun U4() {
    val context = LocalContext.current
    val database = remember {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "inventory_database"
        ).build()
    }

    val repository = remember {
        AppRepository(database.productDao(), database.orderDao())
    }

    val viewModel: AppViewModel = viewModel(
        factory = AppViewModelFactory(repository)
    )

    InventoryApp(viewModel = viewModel)
}

@Composable
fun InventoryApp(viewModel: AppViewModel) {
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    val selectedProducts = remember { mutableStateListOf<Product>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- SECTION 1: Add New Product ---
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add Product", style = MaterialTheme.typography.titleMedium)

                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val pPrice = price.toLongOrNull() ?: 0L
                            val pQty = quantity.toIntOrNull() ?: 0
                            if (name.isNotBlank() && pPrice > 0 && pQty > 0) {
                                viewModel.addProduct(name, pPrice, pQty)
                                name = ""
                                price = ""
                                quantity = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Product")
                    }
                }
            }
        }

        // --- SECTION 2: Available Products & Create Order ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Select Products to Order", style = MaterialTheme.typography.titleMedium)

                Button(
                    onClick = {
                        if (selectedProducts.isNotEmpty()) {
                            viewModel.createOrder(selectedProducts.toList())
                            selectedProducts.clear()
                        }
                    },
                    enabled = selectedProducts.isNotEmpty()
                ) {
                    Text("Place Order (${selectedProducts.size})")
                }
            }
        }

        if (products.isEmpty()) {
            item {
                Text("No products created yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(products) { product ->
                val isSelected = selectedProducts.contains(product)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(product.name, style = MaterialTheme.typography.bodyLarge)
                            Text("Price: $${product.price} | Qty: ${product.quantity}")
                        }
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    selectedProducts.add(product)
                                } else {
                                    selectedProducts.remove(product)
                                }
                            }
                        )
                    }
                }
            }
        }

        // --- SECTION 3: Order History ---
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Order History", style = MaterialTheme.typography.titleMedium)
        }

        if (orders.isEmpty()) {
            item {
                Text("No orders placed yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(orders) { order ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Order #${order.id}", style = MaterialTheme.typography.titleSmall)
                        Text("Date: ${order.orderDate}")
                        Text("Items:")
                        order.productList.forEach { p ->
                            Text("  - ${p.name} ($${p.price})")
                        }
                    }
                }
            }
        }
    }
}
