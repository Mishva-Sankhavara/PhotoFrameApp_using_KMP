package com.example.babyframes.frames

import com.example.babyframes.data.repository.ImageRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class AllFramesUiState(
    val images: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AllFramesViewModel(
    private val repo: ImageRepository,
    private val categoryId: Int
) {

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _ui = MutableStateFlow(AllFramesUiState(isLoading = true))
    val ui: StateFlow<AllFramesUiState> = _ui

    init {
        load()
    }

    fun load() {
        _ui.value = _ui.value.copy(isLoading = true)

        scope.launch {
            try {
                val images = repo.fetchImagesByCategory(categoryId)

                println("🎉 IMAGES LOADED IN VIEWMODEL → ${images.size}")

                _ui.value = AllFramesUiState(
                    images = images,
                    isLoading = false,
                    error = null
                )

            } catch (e: Exception) {
                println("❌ ERROR IN VIEWMODEL LOAD → ${e.message}")

                _ui.value = AllFramesUiState(
                    images = emptyList(),
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}

