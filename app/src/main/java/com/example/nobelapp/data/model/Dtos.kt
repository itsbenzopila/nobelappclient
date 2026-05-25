package com.example.nobelapp.data.model

import kotlinx.serialization.Serializable
import com.example.nobelapp.domain.model.Laureate

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class TokenResponse(val token: String)

@Serializable
data class PrizeDto(
    val id: String,
    val year: Int,
    val category: String,
    val name: String,
    val motivation: String? = null,
    val country: String? = null,
    val portraitUrl: String? = null
)

// Маппер из DTO в Domain
fun PrizeDto.toDomain(isFav: Boolean): Laureate {
    return Laureate(
        id = this.id,
        year = this.year,
        category = this.category,
        fullName = this.name,
        motivation = this.motivation ?: "No motivation provided...",
        country = this.country ?: "Unknown Country",
        portraitUrl = this.portraitUrl,
        isFavorite = isFav
    )
}