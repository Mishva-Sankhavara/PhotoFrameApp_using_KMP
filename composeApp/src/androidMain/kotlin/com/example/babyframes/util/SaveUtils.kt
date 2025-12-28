package com.example.babyframes.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Environment
import android.provider.MediaStore
import android.view.View

object SaveUtils {

    // Must run on MAIN THREAD
    fun captureBitmapOnMain(
        view: View,
        frameX: Float,
        frameY: Float,
        frameWidth: Int,
        frameHeight: Int
    ): Bitmap {

        println("📸 Capturing bitmap on MAIN thread")

        val bitmap = Bitmap.createBitmap(frameWidth, frameHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.translate(-frameX, -frameY)
        view.draw(canvas)

        return bitmap
    }

    // Runs on IO thread
    fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
        return try {
            val filename = "frame_${System.currentTimeMillis()}.png"

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/BabyFrames"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: return false

            // FIX: Safely unwrap OutputStream
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                // write bitmap to output stream
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            } ?: run {
                println("❌ OutputStream was null")
                return false
            }

            // Mark as complete
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)

            println("✅ Image saved to gallery → $uri")
            true

        } catch (e: Exception) {
            println("❌ Save error: ${e.message}")
            false
        }
    }

}