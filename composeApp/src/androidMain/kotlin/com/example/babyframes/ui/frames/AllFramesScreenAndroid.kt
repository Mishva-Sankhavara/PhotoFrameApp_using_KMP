package com.example.babyframes.ui.frames

import android.Manifest
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.example.babyframes.AllFramesListContentAndroid
import com.example.babyframes.frames.AllFramesUiState
import com.example.babyframes.frames.AllFramesViewModel
import com.example.babyframes.util.FrameImageDialog
import com.example.babyframes.data.repository.ImageRepository
import com.example.babyframes.SelectedImage
import com.example.babyframes.data.remote.createHttpClient
import io.ktor.client.HttpClient

// Convert uri → bitmap
private fun uriToBitmap(activity: Activity?, uri: Uri): Bitmap? {
    println("📸 Converting URI → Bitmap: $uri")

    return try {
        activity?.contentResolver?.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        }
    } catch (e: Exception) {
        println("❌ Bitmap conversion failed: ${e.message}")
        null
    }
}

@Composable
fun AllFramesScreenAndroid(
    categoryId: Int,
    categoryName: String,
    onBack: () -> Unit,
    onOpenEditor: (String, SelectedImage) -> Unit
) {
    println("🟦 AllFramesScreenAndroid Loaded — categoryId=$categoryId")

    val activity = LocalActivity.current

    val client: HttpClient = remember { createHttpClient() }
    val repo: ImageRepository = remember { ImageRepository(client) }

    val viewModel: AllFramesViewModel =
        remember { AllFramesViewModel(repo, categoryId) }

    val state: AllFramesUiState by viewModel.ui.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedFrame by remember { mutableStateOf<String?>(null) }

    val galleryPermission =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

    val cameraPermission = Manifest.permission.CAMERA

    val requestPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            println("🔐 Permission result → $it")
        }

    val pickGallery =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            println("🖼️ Gallery URI → $uri")

            if (uri != null && selectedFrame != null) {
                val bmp = uriToBitmap(activity, uri)
                if (bmp != null) {
                    println("🖼️ Gallery Bitmap Converted")
                    onOpenEditor(selectedFrame!!, SelectedImage.FromBitmap(bmp))
                }
            }
        }

    val pickCamera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
            println("📸 Camera Bitmap → $bmp")

            if (bmp != null && selectedFrame != null) {
                onOpenEditor(selectedFrame!!, SelectedImage.FromBitmap(bmp))
            }
        }

    // UI content wrapper
    AllFramesListContentAndroid(
        state = state,
        title = categoryName,
        onBack = onBack,
        onFrameClick = { url ->
            println("🖼️ Frame Clicked → $url")
            selectedFrame = url
            showDialog = true
        }
    )

    if (showDialog) {
        FrameImageDialog(
            onDismiss = { showDialog = false },
            onPickCamera = {
                println("📸 User picked camera")
                requestPermissionLauncher.launch(arrayOf(cameraPermission))
                pickCamera.launch(null)
            },
            onPickGallery = {
                println("🖼️ User picked gallery")
                requestPermissionLauncher.launch(arrayOf(galleryPermission))
                pickGallery.launch("image/*")
            }
        )
    }
}
