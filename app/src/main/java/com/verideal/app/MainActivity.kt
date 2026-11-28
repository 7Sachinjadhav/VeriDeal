package com.verideal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.verideal.app.navigation.AppNavigation
import com.verideal.app.ui.theme.VeriDealTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeriDealTheme {
                AppNavigation()
            }
        }
    }
}
