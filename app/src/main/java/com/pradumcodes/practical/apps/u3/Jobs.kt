package com.pradumcodes.practical.apps.u3

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable
fun Jobs() {

    var logs by remember { mutableStateOf("") }
    var useSupervisor by remember { mutableStateOf(false) }

    val handler = CoroutineExceptionHandler { _, error ->
        logs += "Error: ${error.message}\n"
    }

    val scope = remember(useSupervisor) {

        val job = if (useSupervisor) {
            SupervisorJob()
        } else {
            Job()
        }

        CoroutineScope(
            Dispatchers.Main + job + handler
        )
    }

    DisposableEffect(scope) {
        onDispose {
            scope.cancel()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Button(onClick = {
            useSupervisor = !useSupervisor
            logs = ""
        }) {
            Text(
                if (useSupervisor) "SupervisorJob"
                else "Job"
            )
        }

        Button(onClick = {

            logs = ""

            scope.launch {

                logs += "Child A started\n"

                delay(2000)

                throw RuntimeException("Child A failed")
            }

            scope.launch {

                logs += "Child B started\n"

                try {
                    delay(5000)
                    logs += "Child B completed\n"
                } finally {
                    if (!isActive) {
                        logs += "Child B cancelled\n"
                    }
                }
            }

        }) {
            Text("Start Coroutines")
        }

        Text(logs)
    }
}