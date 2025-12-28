package com.example.babyframes.ui.home

import com.example.babyframes.CategoryData
import com.example.babyframes.data.repository.HomeRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class HomeUiState(
    val categories: List<CategoryData> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class HomeViewModel(
    private val repo: HomeRepository
) {

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _ui = MutableStateFlow(HomeUiState())
    val ui: StateFlow<HomeUiState> = _ui

    init {
        loadCategories()
    }

    fun loadCategories() {
        println("🚀 Loading categories…")

        _ui.value = HomeUiState(isLoading = true)

        scope.launch {
            try {
                val list = repo.fetchCategories()
                println("🎉 Categories Loaded → ${list.size}")

                _ui.value = HomeUiState(
                    categories = list,
                    isLoading = false
                )

            } catch (e: Exception) {
                println("❌ ERROR GETTING CATEGORIES → ${e.message}")
                _ui.value = HomeUiState(error = e.message, isLoading = false)
            }
        }
    }
}
