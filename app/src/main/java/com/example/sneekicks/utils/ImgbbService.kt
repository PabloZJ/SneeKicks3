package com.example.sneekicks.utils

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImgbbService {
    private const val API_KEY = "debac991870a84f22cd0b854760f157e"

    suspend fun uploadImage(file: File): String? = withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient()
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "image",
                    file.name,
                    file.asRequestBody("image/*".toMediaTypeOrNull())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.imgbb.com/1/upload?key=$API_KEY")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val bodyString = response.body?.string() ?: return@withContext null
                val json = JSONObject(bodyString)
                return@withContext json.getJSONObject("data").getString("url")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }
}
