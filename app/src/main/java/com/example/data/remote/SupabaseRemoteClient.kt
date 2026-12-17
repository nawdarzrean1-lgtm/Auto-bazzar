package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class SupabaseRemoteClient {
  private val baseUrl: String = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
  private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()

  val isConfigured: Boolean
    get() =
      baseUrl.startsWith("https://") &&
        !baseUrl.contains("YOUR_SUPABASE_URL") &&
        anonKey.isNotBlank() &&
        !anonKey.contains("YOUR_SUPABASE_ANON_KEY")

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .build()

  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val listType = Types.newParameterizedType(List::class.java, SupabaseCarDto::class.java)
  private val listAdapter = moshi.adapter<List<SupabaseCarDto>>(listType)
  private val itemAdapter = moshi.adapter(SupabaseCarDto::class.java)

  suspend fun fetchCarListings(): Result<List<SupabaseCarDto>> =
    withContext(Dispatchers.IO) {
      if (!isConfigured) {
        return@withContext Result.failure(IllegalStateException("Supabase credentials not configured"))
      }
      runCatching {
        val request =
          Request.Builder()
            .url("$baseUrl/rest/v1/car_listings?select=*&order=created_at.desc")
            .get()
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
          val body = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            throw IOException("Supabase fetch failed (${response.code}): $body")
          }
          listAdapter.fromJson(body) ?: emptyList()
        }
      }
    }

  suspend fun upsertCarListings(items: List<SupabaseCarDto>): Result<List<SupabaseCarDto>> =
    withContext(Dispatchers.IO) {
      if (!isConfigured) {
        return@withContext Result.failure(IllegalStateException("Supabase credentials not configured"))
      }
      runCatching {
        val json = listAdapter.toJson(items)
        val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request =
          Request.Builder()
            .url("$baseUrl/rest/v1/car_listings")
            .post(requestBody)
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "resolution=merge-duplicates,return=representation")
            .build()

        client.newCall(request).execute().use { response ->
          val body = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            throw IOException("Supabase insert failed (${response.code}): $body")
          }
          listAdapter.fromJson(body) ?: items
        }
      }
    }

  suspend fun insertCarListing(item: SupabaseCarDto): Result<SupabaseCarDto> =
    withContext(Dispatchers.IO) {
      if (!isConfigured) {
        return@withContext Result.failure(IllegalStateException("Supabase credentials not configured"))
      }
      runCatching {
        val json = itemAdapter.toJson(item)
        val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request =
          Request.Builder()
            .url("$baseUrl/rest/v1/car_listings")
            .post(requestBody)
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=representation")
            .build()

        client.newCall(request).execute().use { response ->
          val body = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            throw IOException("Supabase insert failed (${response.code}): $body")
          }
          listAdapter.fromJson(body)?.firstOrNull() ?: item
        }
      }
    }

  suspend fun deleteCarListing(id: String, ownerId: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      if (!isConfigured) {
        return@withContext Result.failure(IllegalStateException("Supabase credentials not configured"))
      }
      runCatching {
        val request =
          Request.Builder()
            .url("$baseUrl/rest/v1/car_listings?id=eq.$id&owner_id=eq.$ownerId")
            .delete()
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .build()

        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            val body = response.body?.string().orEmpty()
            throw IOException("Supabase delete failed (${response.code}): $body")
          }
        }
      }
    }

  suspend fun uploadCarImage(context: Context, imageUri: Uri, objectName: String): Result<String> =
    withContext(Dispatchers.IO) {
      if (!isConfigured) {
        return@withContext Result.failure(IllegalStateException("Supabase credentials not configured"))
      }
      runCatching {
        val jpegBytes = compressImageUriToJpeg(context, imageUri)
        val path = "listings/$objectName.jpg"
        val requestBody = jpegBytes.toRequestBody("image/jpeg".toMediaType())
        val request =
          Request.Builder()
            .url("$baseUrl/storage/v1/object/car-images/$path")
            .post(requestBody)
            .addHeader("apikey", anonKey)
            .addHeader("Authorization", "Bearer $anonKey")
            .addHeader("Content-Type", "image/jpeg")
            .addHeader("x-upsert", "true")
            .build()

        client.newCall(request).execute().use { response ->
          val body = response.body?.string().orEmpty()
          if (!response.isSuccessful) {
            throw IOException("Supabase Storage upload failed (${response.code}): $body")
          }
          "$baseUrl/storage/v1/object/public/car-images/$path"
        }
      }
    }

  private fun compressImageUriToJpeg(context: Context, uri: Uri): ByteArray {
    val rawBytes =
      context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IOException("Unable to read selected image")
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val maxDim = 1280
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
      sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap =
      BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        ?: return rawBytes
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
    bitmap.recycle()
    return out.toByteArray()
  }
}
