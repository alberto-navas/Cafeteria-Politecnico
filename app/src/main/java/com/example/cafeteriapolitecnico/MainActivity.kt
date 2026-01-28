package com.example.cafeteriapolitecnico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.cafeteriapolitecnico.ui.PantallaCafeteria
import com.example.cafeteriapolitecnico.ui.theme.CafeteriapolitecnicoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CafeteriapolitecnicoTheme {
                PantallaCafeteria()
            }
        }
    }
}
