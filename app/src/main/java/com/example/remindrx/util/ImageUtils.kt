package com.example.remindrx.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ImageUtils {
    fun saveImageToInternalStorage(context: Context, imageUri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
            val file = File(context.filesDir, "medicine_images")
            if (!file.exists()) {
                file.mkdirs()
            }
            val imageFile = File(file, "${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(imageFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            imageFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getImageUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun deleteImage(imagePath: String?) {
        if (imagePath != null) {
            try {
                File(imagePath).delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

