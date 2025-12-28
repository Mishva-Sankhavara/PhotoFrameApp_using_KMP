package com.example.babyframes

import android.graphics.Bitmap

sealed class SelectedImage {
    data class FromBitmap(val bitmap: Bitmap) : SelectedImage()
}


//package com.example.babyframes
//
//import android.graphics.Bitmap
//import android.net.Uri
//
//sealed class SelectedImage {
//    data class FromGallery(val uri: Uri) : SelectedImage()
//    data class FromCamera(val bitmap: Bitmap) : SelectedImage()
//}
