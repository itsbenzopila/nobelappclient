package com.example.nobelapp.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.nobelapp.domain.model.Laureate
import com.example.nobelapp.domain.model.UiState
import com.example.nobelapp.domain.repository.PrizeRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrizeListScreen(prizeRepo: PrizeRepository, onLaureateClick: (Laureate) -> Unit, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    var uiState by remember { mutableStateOf<UiState<List<Laureate>>>(UiState.Loading) }

    // Фильтры
    var filterYear by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Physics", "Chemistry", "Medicine", "Literature", "Peace", "Economics")
    var expanded by remember { mutableStateOf(false) }

    fun loadData() {
        uiState = UiState.Loading
        scope.launch {
            val data = prizeRepo.getLaureates()
            uiState = if (data.isNotEmpty()) UiState.Success(data) else UiState.Error("Не удалось загрузить данные")
        }
    }

    LaunchedEffect(Unit) { loadData() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Лауреаты") }, actions = { TextButton(onClick = onLogout) { Text("Выйти") } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // Блок фильтров
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = filterYear, onValueChange = { filterYear = it }, label = { Text("Год") }, modifier = Modifier.weight(1f))
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = filterCategory, onValueChange = {}, readOnly = true, label = { Text("Категория") }, modifier = Modifier.menuAnchor())
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { filterCategory = cat; expanded = false })
                        }
                    }
                }
            }

            when (val state = uiState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is UiState.Error -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { loadData() }) { Text("Повторить") }
                }
                is UiState.Success -> {
                    // Применяем фильтры локально
                    val filteredList = state.data.filter {
                        (filterYear.isEmpty() || it.year.toString() == filterYear) &&
                                (filterCategory == "All" || it.category.equals(filterCategory, ignoreCase = true))
                    }
                    LazyColumn {
                        items(filteredList, key = { it.id }) { laureate ->
                            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clickable { onLaureateClick(laureate) }) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(laureate.fullName, style = MaterialTheme.typography.titleMedium)
                                        Text("${laureate.category} • ${laureate.year}", style = MaterialTheme.typography.bodyMedium)
                                        Text(laureate.motivation.take(100) + "...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            if (prizeRepo.toggleFavorite(laureate.id, laureate.isFavorite)) {
                                                // Обновляем стейт для UI
                                                val newList = state.data.map { if (it.id == laureate.id) it.copy(isFavorite = !it.isFavorite) else it }
                                                uiState = UiState.Success(newList)
                                            }
                                        }
                                    }) {
                                        Icon(imageVector = if (laureate.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null, tint = if (laureate.isFavorite) Color.Red else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}