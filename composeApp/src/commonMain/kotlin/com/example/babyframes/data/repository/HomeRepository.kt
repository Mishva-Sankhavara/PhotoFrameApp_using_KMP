package com.example.babyframes.data.repository

import com.example.babyframes.CategoriesResponse
import com.example.babyframes.CategoryData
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

class HomeRepository(
    private val client: HttpClient
) {

    private val url =
        "https://babyframeshub.3ftechnolabs.com/api/v1/getCategoriesByPackageName"

    private val token =
        "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9fe5re84gf56gre48d1re4dsg15er48dgf1re56re21reg65"

    suspend fun fetchCategories(): List<CategoryData> = withContext(Dispatchers.Default) {

        println("📡 FETCH CATEGORIES → $url")

        // 🔥 Correct body (matches API requirement)
        val body = """
        {
            "package_name": "demo",
            "language_name": "English"
        }
        """.trimIndent()

        println("📦 BODY → $body")

        val response: HttpResponse = client.post(url) {
            header("Authorization", token)
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        val raw = response.bodyAsText()
        println("🔥 RAW CATEGORY RESPONSE →")
        println(raw)

        try {
            val parsed = response.body<CategoriesResponse>()
            println("✅ PARSED CATEGORY RESPONSE → $parsed")

            return@withContext parsed.data

        } catch (e: Exception) {
            println("❌ CATEGORY PARSE ERROR → ${e.message}")
            throw e
        }
    }
}