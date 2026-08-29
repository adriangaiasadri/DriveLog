package com.example.drivelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.drivelog.navigation.AppNavigation
import com.example.drivelog.ui.theme.DriveLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DriveLogTheme {
                // El enrutador toma el control total de la pantalla
                AppNavigation()
            }
        }
    }
}