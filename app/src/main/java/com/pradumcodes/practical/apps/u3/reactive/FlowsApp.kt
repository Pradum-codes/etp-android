package com.pradumcodes.practical.apps.u3.reactive

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transform

enum class Role {
    DEV, ADMIN,
}

data class User(
    val name: String,
    val email: String,
    val role: Role = Role.DEV,
)

val data = listOf(
    User("Pradum Kumar", "pradumky803@gmail.com", Role.ADMIN),
    User("Shivam Kumar", "shivam@gmail.com"),
    User("Satyam Kumar", "satyam@gmail.com"),
)


fun gettingData(): Flow<User> = flow {
    emit(data[0])
    delay(2000)
    emit(data[1])
    delay(2000)
    emit(data[2])
}

@Composable
fun FlowsApp() {
    var logs by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        gettingData()
            // 1. filter(): Zero or one value per input (filters out ADMIN)
            .filter { user -> user.role == Role.DEV }
            // 2. map(): Exactly one value per input (transforms User into String)
            .map { user -> "${user.name} (${user.email})" }
            // 3. transform(): Zero, one, or multiple values per input (emits 2 logs per item)
            .transform { userDetails ->
                emit("[START] Processing: $userDetails")
                emit("[DONE] Saved: $userDetails\n")
            }
            .collect { log ->
                logs += "$log\n"
            }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = logs)
    }
}
