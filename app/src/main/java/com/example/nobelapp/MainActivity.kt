package com.example.nobelapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.nobelapp.data.repository.AuthRepositoryImpl
import com.example.nobelapp.data.repository.PrizeRepositoryImpl
import com.example.nobelapp.domain.model.Laureate
import com.example.nobelapp.presentation.screens.DetailScreen
import com.example.nobelapp.presentation.screens.LoginScreen
import com.example.nobelapp.presentation.screens.PrizeListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ручной DI для наших репозиториев
        val authRepo = AuthRepositoryImpl()
        val prizeRepo = PrizeRepositoryImpl()

        setContent {
            // Управление навигацией без Navigation Compose / ViewModel
            var currentScreen by remember { mutableStateOf("login") }
            var selectedLaureate by remember { mutableStateOf<Laureate?>(null) }

            when (currentScreen) {
                "login" -> LoginScreen(
                    authRepo = authRepo,
                    onLoginSuccess = { currentScreen = "prizes" }
                )
                "prizes" -> PrizeListScreen(
                    prizeRepo = prizeRepo,
                    onLogout = {
                        authRepo.logout()
                        currentScreen = "login"
                    },
                    onLaureateClick = { laureate ->
                        selectedLaureate = laureate
                        currentScreen = "details"
                    }
                )
                "details" -> selectedLaureate?.let { laureate ->
                    DetailScreen(
                        laureate = laureate,
                        onBack = { currentScreen = "prizes" }
                    )
                }
            }
        }
    }
}