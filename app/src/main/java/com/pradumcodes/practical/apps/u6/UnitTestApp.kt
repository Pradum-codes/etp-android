package com.pradumcodes.practical.apps.u6

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class Calculator {
    fun add(a: Int, b: Int): Int {
        return a + b
    }

    fun sub(a: Int, b: Int): Int {
        if (b > a) return b - a
        return a - b
    }
}

@Composable
fun UnitTestApp() {
    var inputA by remember { mutableStateOf("") }
    var inputB by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("Result: -") }

    val calculator = remember { Calculator() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextField(
            value = inputA,
            onValueChange = { inputA = it },
            label = { Text("Enter Number A") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = inputB,
            onValueChange = { inputB = it },
            label = { Text("Enter Number B") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    val numA = inputA.toIntOrNull() ?: 0
                    val numB = inputB.toIntOrNull() ?: 0
                    resultText = "Result: ${calculator.add(numA, numB)}"
                }
            ) {
                Text("Add")
            }

            Button(
                onClick = {
                    val numA = inputA.toIntOrNull() ?: 0
                    val numB = inputB.toIntOrNull() ?: 0
                    resultText = "Result: ${calculator.sub(numA, numB)}"
                }
            ) {
                Text("Subtract")
            }
        }

        Text(text = resultText)
    }
}