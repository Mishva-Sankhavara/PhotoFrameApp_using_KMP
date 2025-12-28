package com.example.babyframes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.babyframes.ui.editor.EditorScreenAndroid
import com.example.babyframes.ui.frames.AllFramesScreenAndroid
import com.example.babyframes.ui.home.HomeScreenAndroid

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        println("🟢 MainActivity Created")

        setContent {

            var selectedCategory by remember {
                mutableStateOf<Pair<Int, String>?>(null)
            }

            var editorData by remember {
                mutableStateOf<Pair<String, SelectedImage>?>(null)
            }

            when {
                editorData != null -> {
                    println("➡️ Navigating to EditorScreenAndroid with frameUrl=${editorData!!.first}")

                    EditorScreenAndroid(
                        frameUrl = editorData!!.first,
                        selectedImage = editorData!!.second,
                        onBack = {
                            println("⬅️ Back pressed in EditorScreen → Returning to AllFramesScreen")
                            editorData = null
                        }
                    )
                }

                selectedCategory != null -> {
                    println("➡️ Navigating to AllFramesScreenAndroid with categoryId=${selectedCategory!!.first}")

                    AllFramesScreenAndroid(
                        categoryId = selectedCategory!!.first,
                        categoryName = selectedCategory!!.second,
                        onBack = {
                            println("⬅️ Back pressed in AllFrames → Returning to Home")
                            selectedCategory = null
                        },
                        onOpenEditor = { url, img ->
                            println("➡️ Editor open request: Frame=$url, Image=$img")
                            editorData = url to img
                        }
                    )
                }

                else -> {
                    println("🏠 Showing HomeScreen")

                    HomeScreenAndroid(
                        onSeeAll = { id, name ->
                            selectedCategory = id to name
                        },
                        onOpenEditor = { frameUrl, img ->
                            editorData = frameUrl to img
                        }
                    )

                }
            }
        }
    }
}
