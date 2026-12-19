package com.example.quizspark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.quizspark.UserInterface.Navigation.QuizSparkNavHost
import com.example.quizspark.ui.theme.QuizSparkTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            QuizSparkTheme {
                QuizSparkNavHost()
            }
        }
    }
}