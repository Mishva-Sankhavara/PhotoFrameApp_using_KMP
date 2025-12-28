package com.example.babyframes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.babyframes.frames.AllFramesUiState
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllFramesListContentAndroid(
    state: AllFramesUiState,
    title: String,
    onBack: () -> Unit,
    onFrameClick: (String) -> Unit,
    baseUrl: String = "https://babyframeshub.3ftechnolabs.com/upload/"
) {
    println("🎨 UI Build → AllFramesListContentAndroid")
    println("🎨 State → loading=${state.isLoading} images=${state.images.size}")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },

                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF3EDF7))
        ) {
            when {
                state.isLoading -> {
                    println("⏳ Loading frames…")
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                state.error != null -> {
                    println("❌ UI ERROR → ${state.error}")
                    Text(
                        text = "Error: ${state.error}",
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    println("🎨 Displaying ${state.images.size} images")

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.images) { imgPath ->
                            val fullUrl = baseUrl + imgPath
                            println("🖼️ UI → Loading image → $fullUrl")

                            Card(
                                modifier = Modifier
                                    .height(180.dp)
                                    .clickable { onFrameClick(fullUrl) }
                            ) {
                                KamelImage(
                                    resource = asyncPainterResource(fullUrl),
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
