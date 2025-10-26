package com.example.sneekicks.ui.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

fun copyUriToFile(context: Context, uri: Uri): Uri {
    val inputStream = context.contentResolver.openInputStream(uri) ?: return uri
    val file = File(context.filesDir, "profile_${System.currentTimeMillis()}.jpg")
    inputStream.use { input ->
        FileOutputStream(file).use { output ->
            input.copyTo(output)
        }
    }
    return Uri.fromFile(file)
}