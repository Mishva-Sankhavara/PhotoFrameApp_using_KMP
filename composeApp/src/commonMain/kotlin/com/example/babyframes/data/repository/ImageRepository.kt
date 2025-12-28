package com.example.babyframes.data.repository

import com.example.babyframes.ImagesResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageRepository(
    private val client: HttpClient
) {

    private val url = "https://babyframeshub.3ftechnolabs.com/api/v1/getImagesByCategoryId"

    private val token =
        "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9fe5re84gf56gre48d1re4dsg15er48dgf1re56re21reg65"

    suspend fun fetchImagesByCategory(categoryId: Int): List<String> =
        withContext(Dispatchers.Default) {

            println("📡 FETCH IMAGES → $url")

            val body = """
            {
                "package_name": "demo",
                "app_name": "demo",
                "category_id": "$categoryId"
            }
        """.trimIndent()

            println("📦 IMAGES BODY → $body")

            val response: HttpResponse = client.post(url) {
                header("Authorization", token)
                contentType(ContentType.Application.Json)
                setBody(body)
            }

            val raw = response.bodyAsText()
            println("🔥 RAW IMAGES RESPONSE →")
            println(raw)

            try {
                val parsed = response.body<ImagesResponse>()
                println("✅ PARSED IMAGES → $parsed")

                return@withContext parsed.categories?.firstOrNull()?.images ?: emptyList()

            } catch (e: Exception) {
                println("❌ IMAGE PARSE ERROR → ${e.message}")
                throw e
            }
        }
}