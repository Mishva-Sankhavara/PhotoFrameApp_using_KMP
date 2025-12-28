package com.example.babyframes.ui.home

import android.Manifest
import android.app.Activity
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import com.example.babyframes.util.FrameImageDialog
import com.example.babyframes.data.repository.HomeRepository
import com.example.babyframes.SelectedImage
import com.example.babyframes.data.remote.createHttpClient

private fun uriToBitmap(activity: Activity?, uri: Uri) =
    activity?.contentResolver?.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it)
    }

@Composable
fun HomeScreenAndroid(
    onSeeAll: (Int, String) -> Unit,
    onOpenEditor: (String, SelectedImage) -> Unit
) {
    println("🏠 HomeScreenAndroid Started")

    val activity = LocalActivity.current
    val viewModel = remember { HomeViewModel(HomeRepository(createHttpClient())) }
    val state by viewModel.ui.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var selectedFrameUrl by remember { mutableStateOf<String?>(null) }

    val galleryPermission =
        if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

    val cameraPermission = Manifest.permission.CAMERA

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            println("🔐 Home Permissions: $it")
        }

    val pickGallery =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            println("🖼️ Gallery Pick → $uri")

            if (uri != null && selectedFrameUrl != null) {
                val bmp = uriToBitmap(activity, uri)
                if (bmp != null) {
                    println("🟢 Sending image to Editor")
                    onOpenEditor(selectedFrameUrl!!, SelectedImage.FromBitmap(bmp))
                }
            }
        }

    val pickCamera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
            println("📸 Camera Result → $bmp")

            if (bmp != null && selectedFrameUrl != null) {
                onOpenEditor(selectedFrameUrl!!, SelectedImage.FromBitmap(bmp))
            }
        }

    // ---- DRAW COMMON UI ----
    HomeScreen(
        state = state,
        onSeeAll = onSeeAll,
        onImageClick = { frameUrl ->
            println("🖼️ Home Image Click → Opening picker dialog…")
            selectedFrameUrl = frameUrl
            showDialog = true
        }
    )

    // ---- DIALOG ----
    if (showDialog) {
        FrameImageDialog(
            onDismiss = { showDialog = false },
            onPickCamera = {
                permissionLauncher.launch(arrayOf(cameraPermission))
                pickCamera.launch(null)
            },
            onPickGallery = {
                permissionLauncher.launch(arrayOf(galleryPermission))
                pickGallery.launch("image/*")
            }
        )
    }
}
