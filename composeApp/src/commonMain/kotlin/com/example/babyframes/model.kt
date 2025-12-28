package com.example.babyframes

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------------- Home Screen Models ----------------

@Serializable
data class CategoriesResponse(
    val success: Boolean,
    val language: String,

    @SerialName("package")
    val pkg: String,

    val data: List<CategoryData>
)

@Serializable
data class CategoryData(
    @SerialName("category_id") val categoryId: Int,
    @SerialName("category_name") val categoryName: String,
    @SerialName("category_image") val categoryImage: String,
    val images: List<String>
)


// ---------------- All Frames Screen Models ----------------

@Serializable
data class ImagesResponse(
    val status: String? = null,

    @SerialName("categories")
    val categories: List<ImageCategoryData>? = null
)

@Serializable
data class ImageCategoryData(
    val images: List<String> = emptyList()
)

