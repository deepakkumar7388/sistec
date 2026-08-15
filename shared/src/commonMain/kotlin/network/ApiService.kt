package network

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object ApiConstants {
    const val BASE_URL = "https://digitalpassbackend.onrender.com"
}

class ApiService {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    suspend fun loginUser(loginData: Map<String, String>): Map<String, String> {
        return client.post("${ApiConstants.BASE_URL}/login-user") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }.body()
    }

    // Additional endpoints can be added here mirroring the Retrofit interface
}
