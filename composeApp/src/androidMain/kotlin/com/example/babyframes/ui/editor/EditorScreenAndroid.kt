package com.example.babyframes.ui.editor

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.Alignment
import com.example.babyframes.PhotoState
import com.example.babyframes.SelectedImage
import com.example.babyframes.util.SaveUtils
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreenAndroid(
    frameUrl: String,
    selectedImage: SelectedImage,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val photoState = remember { PhotoState() }
    val userBitmap = (selectedImage as SelectedImage.FromBitmap).bitmap.asImageBitmap()

    var frameSize by remember { mutableStateOf(IntSize.Zero) }
    var frameOffsetX by remember { mutableStateOf(0f) }
    var frameOffsetY by remember { mutableStateOf(0f) }
    val view = LocalView.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editor Screen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // Editor canvas (fills available space except save button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // User image layer (movable / pinchable / rotatable)
                Image(
                    bitmap = userBitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures(
                                panZoomLock = false
                            ) { centroid, pan, zoom, rotation ->

                                // --- SCALE ---
                                val newScale = (photoState.scale.value * zoom)
                                    .coerceIn(0.5f, 0.1f)
                                photoState.scale.value = newScale

                                // --- DRAG (single finger OR part of pinch) ---
                                val frameW = frameSize.width.toFloat()
                                val frameH = frameSize.height.toFloat()

                                val newX = photoState.offsetX.value + pan.x
                                val newY = photoState.offsetY.value + pan.y

                                val maxX = (frameW * (photoState.scale.value - 1)).coerceAtLeast(0f)
                                val maxY = (frameH * (photoState.scale.value - 1)).coerceAtLeast(0f)

                                photoState.offsetX.value = newX.coerceIn(-maxX, maxX)
                                photoState.offsetY.value = newY.coerceIn(-maxY, maxY)

                                // --- ROTATION ---
                                photoState.rotation.value += rotation
                            }
                        }
                        .graphicsLayer(
                            scaleX = photoState.scale.value,
                            scaleY = photoState.scale.value,
                            rotationZ = photoState.rotation.value,
                            translationX = photoState.offsetX.value,
                            translationY = photoState.offsetY.value
                        )

                )

                // Frame overlay (fixed) — measured so we can crop & bound user image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .onGloballyPositioned {
                            val pos = it.positionInWindow()
                            frameOffsetX = pos.x
                            frameOffsetY = pos.y
                            frameSize = it.size
                            println("📐 Frame measured: size=$frameSize offset=($frameOffsetX,$frameOffsetY)")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    KamelImage(
                        resource = asyncPainterResource(frameUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // SAVE button: light-blue rounded full-width
            Button(
                onClick = {
                    scope.launch {
                        println("💾 Saving image...")

                        // Step 1 — Capture bitmap ON MAIN THREAD
                        val bitmap = SaveUtils.captureBitmapOnMain(
                            view = view,
                            frameX = frameOffsetX,
                            frameY = frameOffsetY,
                            frameWidth = frameSize.width,
                            frameHeight = frameSize.height
                        )

                        // Step 2 — Save bitmap on IO thread
                        val result = withContext(Dispatchers.IO) {
                            SaveUtils.saveToGallery(view.context, bitmap)
                        }

                        // Step 3 — Toast on MAIN
                        Toast.makeText(
                            view.context,
                            if (result) "Saved to gallery 🎉" else "Save failed ❌",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFADD8FF) // light blue
                ),
                modifier = Modifier.fillMaxWidth().padding(20.dp)
            ) {
                Text("Save Image")
            }

        }
    }
}




//package com.example.babyframes
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.gestures.detectTransformGestures
//import androidx.compose.foundation.layout.*
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.filled.ArrowBack
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.RectangleShape
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.graphics.graphicsLayer
//import androidx.compose.ui.input.pointer.pointerInput
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.layout.onGloballyPositioned
//import androidx.compose.ui.unit.dp
//import io.kamel.image.KamelImage
//import io.kamel.image.asyncPainterResource
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun EditorScreenAndroid(
//    frameUrl: String,
//    selectedImage: SelectedImage,
//    onBack: () -> Unit
//) {
//    println("🛠️ EditorScreen Loaded with frame = $frameUrl")
//    println("🖼️ SelectedImage = $selectedImage")
//
//    val photoState = remember { PhotoState() }
//
//    // We always convert to bitmap before reaching here
//    val userBitmap = (selectedImage as SelectedImage.FromBitmap).bitmap.asImageBitmap()
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Editor Screen") },
//                navigationIcon = {
//                    IconButton(onClick = onBack) {
//                        Icon(
//                            imageVector = Icons.Filled.ArrowBack,
//                            contentDescription = "Back"
//                        )
//                    }
//                }
//            )
//        }
//    ) { padding ->
//
//        Box(
//            modifier = Modifier
//                .padding(padding)
//                .fillMaxSize(),
//            contentAlignment = Alignment.Center
//        ) {
//            // 1️⃣ FRAME PAINTER
//            val painter = asyncPainterResource(frameUrl)
//            var frameWidth by remember { mutableStateOf(0f) }
//            var frameHeight by remember { mutableStateOf(0f) }
//
//            // 2️⃣ USER IMAGE STATE
//            val userBitmap = (selectedImage as SelectedImage.FromBitmap).bitmap.asImageBitmap()
//            val photoState = remember { PhotoState() }
//
//            // 3️⃣ USER IMAGE LAYER (CLIPPED INSIDE FRAME)
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .onGloballyPositioned {
//                        frameWidth = it.size.width.toFloat()
//                        frameHeight = it.size.height.toFloat()
//                    }
//                    .graphicsLayer {
//                        // clip user image INSIDE frame
//                        shape = RectangleShape
//                        clip = true
//                    }
//            ) {
//                Image(
//                    bitmap = userBitmap,
//                    contentDescription = null,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .pointerInput(Unit) {
//                            detectTransformGestures { _, pan, zoom, rotation ->
//
//                                // Update new values
//                                val newScale = photoState.scale.value * zoom
//                                val newX = photoState.offsetX.value + pan.x
//                                val newY = photoState.offsetY.value + pan.y
//
//                                // Restrict scale
//                                photoState.scale.value = newScale.coerceIn(0.8f, 5f)
//
//                                // Boundaries for panning inside frame window
//                                val maxX = frameWidth * (photoState.scale.value - 1)
//                                val maxY = frameHeight * (photoState.scale.value - 1)
//
//                                photoState.offsetX.value = newX.coerceIn(-maxX, maxX)
//                                photoState.offsetY.value = newY.coerceIn(-maxY, maxY)
//
//                                photoState.rotation.value += rotation
//                            }
//                        }
//                        .graphicsLayer(
//                            scaleX = photoState.scale.value,
//                            scaleY = photoState.scale.value,
//                            rotationZ = photoState.rotation.value,
//                            translationX = photoState.offsetX.value,
//                            translationY = photoState.offsetY.value
//                        )
//                )
//            }
//
//            // 4️⃣ FRAME ON TOP (UNCHANGED)
//            KamelImage(
//                resource = painter,
//                contentDescription = null,
//                modifier = Modifier.fillMaxWidth(),
//                contentScale = ContentScale.Fit
//            )
//        }
//
//
////        Box(
////            modifier = Modifier
////                .padding(padding)
////                .fillMaxSize()
////        ) {
////
////            // USER PHOTO LAYER (Move + Zoom + Rotate)
////            Image(
////                bitmap = userBitmap,
////                contentDescription = null,
////                modifier = Modifier
////                    .fillMaxSize()
////                    .pointerInput(Unit) {
////                        detectTransformGestures { _, pan, zoom, rotation ->
////                            photoState.scale.value *= zoom
////                            photoState.rotation.value += rotation
////                            photoState.offsetX.value += pan.x
////                            photoState.offsetY.value += pan.y
////
////                            println("🌀 Gesture → pan=$pan zoom=$zoom rotation=$rotation")
////                        }
////                    }
////                    .graphicsLayer(
////                        scaleX = photoState.scale.value,
////                        scaleY = photoState.scale.value,
////                        rotationZ = photoState.rotation.value,
////                        translationX = photoState.offsetX.value,
////                        translationY = photoState.offsetY.value
////                    )
////            )
////
////            // FIXED FRAME LAYER (Always centered)
////            Box(
////                modifier = Modifier.fillMaxSize(),
////                contentAlignment = androidx.compose.ui.Alignment.Center
////            ) {
////                KamelImage(
////                    resource = asyncPainterResource(frameUrl),
////                    contentDescription = null,
////                    modifier = Modifier
////                        .fillMaxWidth()
////                        .aspectRatio(1f)
////                )
////            }
////        }
//    }
//}
