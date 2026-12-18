package com.aistudio.wamdasocial.krmqvx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudio.wamdasocial.krmqvx.presentation.navigation.AppNavigation
import com.aistudio.wamdasocial.krmqvx.core.theme.WamdaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WamdaTheme {
                AppNavigation()
            }
        }
    }
}
