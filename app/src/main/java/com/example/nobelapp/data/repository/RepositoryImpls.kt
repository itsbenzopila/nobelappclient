package com.example.nobelapp.data.repository

import com.example.nobelapp.data.model.LoginRequest
import com.example.nobelapp.data.model.PrizeDto
import com.example.nobelapp.data.model.TokenResponse
import com.example.nobelapp.data.model.toDomain
import com.example.nobelapp.data.remote.KtorClient
import com.example.nobelapp.domain.model.Laureate
import com.example.nobelapp.domain.repository.AuthRepository
import com.example.nobelapp.domain.repository.PrizeRepository
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthRepositoryImpl : AuthRepository {
    override suspend fun login(username: String, pass: String): Boolean {
        return try {
            val res = KtorClient.httpClient.post("login") { setBody(LoginRequest(username, pass)) }
            if (res.status == HttpStatusCode.OK) {
                KtorClient.authToken = res.body<TokenResponse>().token
                true
            } else false
        } catch (e: Exception) { false }
    }

    override fun logout() { KtorClient.authToken = null }
    override fun isAuthorized() = KtorClient.authToken != null
}

class PrizeRepositoryImpl : PrizeRepository {
    override suspend fun getLaureates(): List<Laureate> {
        return try {
            // Получаем все премии с сервера
            val allPrizes: List<PrizeDto> = KtorClient.httpClient.get("prizes").body()
            // Получаем избранные ID
            val favPrizes: List<PrizeDto> = KtorClient.httpClient.get("users/me/prizes").body()
            val favIds = favPrizes.map { it.id }.toSet()

            allPrizes.map { it.toDomain(isFav = favIds.contains(it.id)) }
        } catch (e: Exception) { emptyList() }
    }

    override suspend fun toggleFavorite(prizeId: String, isFavorite: Boolean): Boolean {
        return try {
            val res = if (isFavorite) {
                KtorClient.httpClient.delete("users/me/prizes/$prizeId")
            } else {
                KtorClient.httpClient.post("users/me/prizes/$prizeId")
            }
            res.status.isSuccess()
        } catch (e: Exception) { false }
    }
}