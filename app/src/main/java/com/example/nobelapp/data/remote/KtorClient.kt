package com.example.nobelapp.data.remote

import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object KtorClient {
    var authToken: String? = null // Храним токен сессии

    val httpClient = HttpClient(OkHttp) {
        defaultRequest {
            url("http://10.0.2.2:8080/") // IP-адрес твоего запущенного бэкенда
            contentType(ContentType.Application.Json)
        }

        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }

        install(Auth) {
            bearer {
                loadTokens { authToken?.let { BearerTokens(it, "") } }
            }
        }
    }
}