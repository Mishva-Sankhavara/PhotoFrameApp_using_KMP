package com.example.babyframes.util

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrameImageDialog(
    onDismiss: () -> Unit,
    onPickCamera: () -> Unit,
    onPickGallery: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(Modifier.padding(24.dp)) {
            Text(
                "Select Image Source",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(20.dp))

            ElevatedButton(
                onClick = { onPickCamera(); onDismiss() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Camera, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Camera")
            }

            Spacer(Modifier.height(12.dp))

            ElevatedButton(
                onClick = { onPickGallery(); onDismiss() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Gallery")
            }
        }
    }
}


//package com.example.babyframes
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.Button
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.window.Dialog
//
//@Composable
//fun FrameImageDialog(
//    onDismiss: () -> Unit,
//    onPickCamera: () -> Unit,
//    onPickGallery: () -> Unit
//) {
//    Dialog(onDismissRequest = onDismiss) {
//        Surface(
//            shape = MaterialTheme.shapes.medium
//        ) {
//            Column(modifier = Modifier.padding(20.dp)) {
//                Text("Choose Image", style = MaterialTheme.typography.titleMedium)
//                Spacer(modifier = Modifier.height(16.dp))
//
//                Button(onClick = { onPickCamera(); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
//                    Text("Choose from Camera")
//                }
//
//                Spacer(modifier = Modifier.height(10.dp))
//
//                Button(onClick = { onPickGallery(); onDismiss() }, modifier = Modifier.fillMaxWidth()) {
//                    Text("Choose from Gallery")
//                }
//            }
//        }
//    }
//}
