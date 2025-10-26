package com.example.sneekicks.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

fun saveBitmapToUri(context: Context, bitmap: Bitmap): Uri {
    val filename = "profile_${System.currentTimeMillis()}.jpg"
    val file = File(context.cacheDir, filename)
    val fos = FileOutputStream(file)
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
    fos.flush()
    fos.close()
    return Uri.fromFile(file)
}