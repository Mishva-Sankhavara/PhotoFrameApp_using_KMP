package com.example.babyframes

import androidx.compose.runtime.mutableStateOf

class PhotoState {
    val scale = mutableStateOf(1f)
    val rotation = mutableStateOf(0f)
    val offsetX = mutableStateOf(0f)
    val offsetY = mutableStateOf(0f)

    fun reset() {
        scale.value = 1f
        rotation.value = 0f
        offsetX.value = 0f
        offsetY.value = 0f
    }
}

