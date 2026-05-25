package com.example.nobelapp.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.nobelapp.domain.model.Laureate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(laureate: Laureate, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали премии") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            laureate.portraitUrl?.let { url ->
                AsyncImage(model = url, contentDescription = "Фото", modifier = Modifier.fillMaxWidth().height(250.dp), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(16.dp))
            }
            Text("Имя: ${laureate.fullName}", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text("Год: ${laureate.year}", style = MaterialTheme.typography.titleMedium)
            Text("Категория: ${laureate.category}", style = MaterialTheme.typography.titleMedium)
            Text("Страна: ${laureate.country}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Text("Мотивация:", style = MaterialTheme.typography.titleMedium)
            Text(laureate.motivation, style = MaterialTheme.typography.bodyLarge)
        }
    }
}