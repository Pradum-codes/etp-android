package com.pradumcodes.practical.apps.u3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ScopeAndContext() {

    var logs by remember { mutableStateOf("") }

    val scope = remember {
        CoroutineScope(
            Dispatchers.Main +
                    Job() +
                    CoroutineName("DemoScope")
        )
    }

    DisposableEffect(Unit) {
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

            scope.launch {

                logs = ""

                logs += "Started: ${Thread.currentThread().name}\n\n"

                val ioThread = withContext(Dispatchers.IO) {

                    delay(2000)

                    Thread.currentThread().name
                }

                logs += "IO: $ioThread\n\n"

                val defaultThread = withContext(Dispatchers.Default) {

                    delay(2000)

                    Thread.currentThread().name
                }

                logs += "Default: $defaultThread\n\n"

                logs += "Completed: ${Thread.currentThread().name}\n"
            }

        }) {
            Text("Start withContext")
        }

        Button(onClick = {

            scope.launch {

                logs += "Coroutine A started\n"
                logs += "Thread: ${Thread.currentThread().name}\n"
                logs += "Name: ${coroutineContext[CoroutineName]?.name}\n"

                delay(5000)

                logs += "Coroutine A completed\n"
            }

        }) {
            Text("Launch A")
        }

        Button(onClick = {

            scope.launch(CoroutineName("ChildB")) {

                logs += "Coroutine B started\n"
                logs += "Thread: ${Thread.currentThread().name}\n"
                logs += "Name: ${coroutineContext[CoroutineName]?.name}\n"

                delay(8000)

                logs += "Coroutine B completed\n"
            }

        }) {
            Text("Launch B")
        }

        Button(onClick = {
            scope.cancel()
            logs += "Scope cancelled\n"
        }) {
            Text("Cancel Scope")
        }

        Text(logs)
    }
}