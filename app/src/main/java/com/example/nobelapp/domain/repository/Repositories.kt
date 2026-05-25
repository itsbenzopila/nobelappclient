package com.example.nobelapp.domain.repository

import com.example.nobelapp.domain.model.Laureate

interface AuthRepository {
    suspend fun login(username: String, pass: String): Boolean
    fun logout()
    fun isAuthorized(): Boolean
}

interface PrizeRepository {
    suspend fun getLaureates(): List<Laureate>
    suspend fun toggleFavorite(prizeId: String, isFavorite: Boolean): Boolean
}