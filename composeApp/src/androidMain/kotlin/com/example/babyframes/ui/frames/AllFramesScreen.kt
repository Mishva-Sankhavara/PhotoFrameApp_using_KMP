package com.example.babyframes.ui.frames

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.example.babyframes.frames.AllFramesViewModel
import com.example.babyframes.data.remote.createHttpClient
import com.example.babyframes.data.repository.ImageRepository
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllFramesScreen(
    categoryId: Int,
    categoryName: String,
    onBack: () -> Unit,
    onFrameClick: (String) -> Unit,
    baseImageUrl: String = "https://babyframeshub.3ftechnolabs.com/upload/"
) {
    println("🖥️ Building AllFramesScreen()")

    val client = remember { createHttpClient() }
    val repo = remember { ImageRepository(client) }
    val viewModel = remember { AllFramesViewModel(repo, categoryId) }
    val state by viewModel.ui.collectAsState()

    println("🎨 UI STATE → images=${state.images.size}, loading=${state.isLoading}, error=${state.error}")

    Scaffold(
        topBar = { TopAppBar(title = { Text("All Frames") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            when {
                state.isLoading -> {
                    println("📍 UI: Loading indicator shown")
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                state.error != null -> {
                    println("📍 UI: ERROR → ${state.error}")
                    Text(
                        text = state.error ?: "Error",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    println("📍 UI: Showing ${state.images.size} images")

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.images) { relativePath ->

                            val fullUrl = baseImageUrl + relativePath
                            println("🖼️ FULL IMAGE URL = $fullUrl")

                            Card(modifier = Modifier.height(180.dp)) {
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
