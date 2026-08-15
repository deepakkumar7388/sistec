package network

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

object ApiClient {
    const val BASE_URL = "https://digitalpassbackend.onrender.com"

    val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
        }
    }

    /**
     * Helper: POST with a Map<String, String> body (most common pattern in the original app).
     */
    suspend fun postMap(endpoint: String, body: Map<String, String>): HttpResponse {
        return httpClient.post("$BASE_URL$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    /**
     * Helper: POST with a raw String body (used for token-only endpoints like logout, getSelfGatePass).
     * The original Retrofit app sends @Body String — which Gson serializes as a JSON string literal.
     */
    suspend fun postString(endpoint: String, body: String): HttpResponse {
        return httpClient.post("$BASE_URL$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    /**
     * Helper: POST with Multipart form data (used for photo uploads like visitor entry).
     */
    suspend fun postMultipart(
        endpoint: String,
        jsonParts: Map<String, String>,
        imageBytes: ByteArray?,
        imageFileName: String = "photo.jpg"
    ): HttpResponse {
        return httpClient.post("$BASE_URL$endpoint") {
            setBody(
                io.ktor.client.request.forms.MultiPartFormDataContent(
                    io.ktor.client.request.forms.formData {
                        // Append text fields
                        jsonParts.forEach { (key, value) ->
                            append(key, value)
                        }
                        // Append file if present
                        if (imageBytes != null && imageBytes.isNotEmpty()) {
                            append("file", imageBytes, Headers.build {
                                append(HttpHeaders.ContentType, "image/jpeg")
                                append(HttpHeaders.ContentDisposition, "filename=\"$imageFileName\"")
                            })
                        }
                    }
                )
            )
        }
    }
}

