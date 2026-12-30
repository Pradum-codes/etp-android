package com.pradumcodes.practical

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pradumcodes.practical.apps.u1.U1
import com.pradumcodes.practical.apps.u2.U2
import com.pradumcodes.practical.apps.u2.repository.ui.UserScreen
import com.pradumcodes.practical.apps.u3.U3
import com.pradumcodes.practical.apps.u4.U4
import com.pradumcodes.practical.apps.u5.U5
import com.pradumcodes.practical.apps.u6.U6
import com.pradumcodes.practical.ui.theme.PracticalTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppContainer(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContainer(modifier: Modifier) {


    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
//        U1()
//        U2()
//        UserScreen()
//        U3()
        U4()
//        U5()
//        U6()
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun AppPreview() {
    AppContainer(modifier = Modifier)
}