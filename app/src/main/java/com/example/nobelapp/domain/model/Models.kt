package com.example.nobelapp.domain.model

// Чистые бизнес-объекты без аннотаций
data class Laureate(
    val id: String,
    val year: Int,
    val category: String,
    val fullName: String,
    val motivation: String,
    val country: String,
    val portraitUrl: String?,
    val isFavorite: Boolean
)

// Состояния экрана для UI
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}