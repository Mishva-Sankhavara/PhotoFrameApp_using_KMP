package com.example.babyframes.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSeeAll: (Int, String) -> Unit,
    onImageClick: (String) -> Unit   // <-- REQUIRED for dialog
) {
    println("🎨 HomeScreen UI Build → loading=${state.isLoading}")

    when {
        state.isLoading -> {
            CircularProgressIndicator(Modifier.padding(30.dp))
        }

        state.error != null -> {
            Text("Error: ${state.error}", color = MaterialTheme.colorScheme.error)
        }

        else -> {
            Column(Modifier.padding(16.dp)) {

                Text(
                    "Frames Image App",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(Modifier.height(16.dp))

                state.categories.forEach { cat ->

                    // ---- TITLE + SEE ALL ----
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cat.categoryName, style = MaterialTheme.typography.titleLarge)

                        Text(
                            "See All",
                            modifier = Modifier.clickable {
                                println("➡️ HomeScreen → SeeAll Click: categoryId=${cat.categoryId}")
                                onSeeAll(cat.categoryId, cat.categoryName)
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // ---- HORIZONTAL IMAGES ----
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(cat.images.size) { i ->
                            val fullUrl =
                                "https://babyframeshub.3ftechnolabs.com/upload/" + cat.images[i]

                            Card(
                                modifier = Modifier
                                    .size(130.dp)
                                    .clickable {
                                        println("🖼️ HomeScreen Image Click → $fullUrl")
                                        onImageClick(fullUrl)
                                    }
                            ) {
                                KamelImage(
                                    resource = asyncPainterResource(fullUrl),
                                    contentDescription = null
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
