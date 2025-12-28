package com.example.babyframes.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeApiResponse(
    val success: Boolean,
    val language: String? = null,
    @SerialName("package") val packageName: String? = null,
    val data: List<HomeCategory> = emptyList()
)

@Serializable
data class HomeCategory(
    @SerialName("category_id") val categoryId: Int,
    @SerialName("category_name") val categoryName: String,
    @SerialName("category_image") val categoryImage: String? = null,
    val images: List<String> = emptyList()
)
