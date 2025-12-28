package com.example.babyframes.data.remote

import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

// Platform-specific engine factory: we'll expect platform modules to provide HttpClient instance creation.
// For simplicity here create a function to create client with provided engine.
fun createHttpClient(engineFactory: HttpClientEngineFactory<*>? = null): HttpClient {
    val client = if (engineFactory != null) {
        HttpClient(engineFactory) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                    }
                )
            }
        }
    } else {
        HttpClient { // fallback (should be replaced by platform-specific engine)
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }
    }
    return client
}
