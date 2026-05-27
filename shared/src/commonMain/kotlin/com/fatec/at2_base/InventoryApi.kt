package com.fatec.at2_base

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class InventoryItem(
    val id: Int,
    val name: String,
    val quantity: Int,
)

@Serializable
data class CreateInventoryItemRequest(
    val name: String,
    val quantity: Int,
)

fun defaultBaseUrl(): String {
    val platformName = getPlatform().name
    return if (platformName.contains("Android", ignoreCase = true)) {
        // Android Emulator -> host machine
        "http://10.103.128.89:8080"
    } else {
        "http://localhost:8080"
    }
}

class InventoryService(
    private val baseUrl: String = defaultBaseUrl(),
    httpClient: HttpClient = createHttpClient(),
) {
    private val client: HttpClient = httpClient.config {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                },
            )
        }
    }

    suspend fun listItems(): List<InventoryItem> {
        val response = client.get("$baseUrl/items") {
            accept(ContentType.Application.Json)
        }
        if (!response.status.isSuccess()) {
            error("GET /items failed: ${response.status}")
        }
        return response.body()
    }

    suspend fun addItem(name: String, quantity: Int): InventoryItem {
        val response = client.post("$baseUrl/items") {
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            accept(ContentType.Application.Json)
            setBody(CreateInventoryItemRequest(name = name, quantity = quantity))
        }
        if (!response.status.isSuccess()) {
            error("POST /items failed: ${response.status}")
        }
        return response.body()
    }
}
