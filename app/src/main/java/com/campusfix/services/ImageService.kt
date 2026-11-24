package com.campusfix.services

import android.content.Context
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.campusfix.R
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Service handling complaint image persistence and loading.
 *
 * Operates locally during development by saving picked images into internal storage
 * instead of uploading to Firebase Storage. Architecture is modular so Firebase Storage
 * upload can be seamlessly integrated in the future without changing the UI layer.
 */
object ImageService {

    /**
     * Saves a local copy of a selected image into internal cache storage.
     * Returns a persistent URI string representing the local file.
     */
    fun saveLocalImage(context: Context, sourceUri: Uri): String {
        return try {
            val imagesDir = File(context.filesDir, "complaint_images").apply {
                if (!exists()) mkdirs()
            }
            val destinationFile = File(imagesDir, "img_${UUID.randomUUID()}.jpg")

            context.contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                FileOutputStream(destinationFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            Uri.fromFile(destinationFile).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to the original URI string
            sourceUri.toString()
        }
    }

    /**
     * Loads a complaint image into an ImageView using Glide, with fallback placeholder.
     */
    fun loadComplaintImage(context: Context, imageUrl: String?, imageView: ImageView) {
        if (!imageUrl.isNullOrBlank()) {
            Glide.with(context)
                .load(Uri.parse(imageUrl))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.ic_upload)
                .error(R.drawable.ic_upload)
                .into(imageView)
        } else {
            imageView.setImageResource(R.drawable.ic_upload)
        }
    }
}
