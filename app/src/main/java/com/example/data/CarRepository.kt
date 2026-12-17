package com.example.data

import android.content.Context
import android.net.Uri
import com.example.data.local.AutoBazarDatabase
import com.example.data.local.CarListingEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.SeedMarketplaceData
import com.example.data.local.UserPreferencesDataStore
import com.example.data.remote.SupabaseRemoteClient
import com.example.data.remote.toSupabaseDto
import com.example.model.AppLanguage
import com.example.model.CarListing
import com.example.model.CloudSyncStatus
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CarRepository(private val appContext: Context) {
  private val db = AutoBazarDatabase.getInstance(appContext)
  private val dao = db.carDao()
  private val prefs = UserPreferencesDataStore(appContext)
  private val remote = SupabaseRemoteClient()

  private val _syncStatus =
    MutableStateFlow(
      if (remote.isConfigured) CloudSyncStatus.SYNCING else CloudSyncStatus.LOCAL_ONLY_NEEDS_SECRETS
    )
  val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

  private val _syncMessage = MutableStateFlow<String?>(null)
  val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

  private var cachedDeviceOwnerId: String? = null

  val isSupabaseConfigured: Boolean
    get() = remote.isConfigured

  val languageFlow: Flow<AppLanguage> = prefs.languageFlow

  val favoriteIdsFlow: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }

  suspend fun getDeviceOwnerId(): String {
    cachedDeviceOwnerId?.let {
      return it
    }
    return prefs.getOrCreateDeviceOwnerId().also { cachedDeviceOwnerId = it }
  }

  fun observeListings(deviceOwnerId: String): Flow<List<CarListing>> =
    dao.observeAllListings().map { entities ->
      entities.map { it.toDomain(currentDeviceOwnerId = deviceOwnerId) }
    }

  suspend fun setLanguage(language: AppLanguage) {
    prefs.setLanguage(language)
  }

  suspend fun initializeAndSync() {
    if (dao.countListings() == 0) {
      dao.upsertListings(SeedMarketplaceData.defaultListings())
    }
    refreshFromSupabase()
  }

  suspend fun refreshFromSupabase() {
    if (!remote.isConfigured) {
      _syncStatus.value = CloudSyncStatus.LOCAL_ONLY_NEEDS_SECRETS
      return
    }
    _syncStatus.value = CloudSyncStatus.SYNCING
    val fetchResult = remote.fetchCarListings()
    fetchResult.fold(
      onSuccess = { remoteItems ->
        if (remoteItems.isEmpty()) {
          val seeds = SeedMarketplaceData.defaultListings()
          val seedResult = remote.upsertCarListings(seeds.map { it.toSupabaseDto() })
          seedResult.fold(
            onSuccess = { seeded ->
              dao.upsertListings(seeded.map { it.toEntity() })
              _syncStatus.value = CloudSyncStatus.CONNECTED
              _syncMessage.value = null
            },
            onFailure = { err ->
              _syncStatus.value = CloudSyncStatus.ERROR
              _syncMessage.value = err.message
            }
          )
        } else {
          val entities = remoteItems.map { it.toEntity() }
          dao.upsertListings(entities)
          val ownerId = getDeviceOwnerId()
          val remoteIds = entities.map { it.id }
          if (remoteIds.isNotEmpty()) {
            dao.pruneRemovedRemoteListings(ownerId, remoteIds)
          }
          _syncStatus.value = CloudSyncStatus.CONNECTED
          _syncMessage.value = null
        }
      },
      onFailure = { err ->
        _syncStatus.value = CloudSyncStatus.ERROR
        _syncMessage.value = err.message
      }
    )
  }

  suspend fun publishCarListing(
    make: String,
    model: String,
    year: Int,
    priceUsd: Int,
    mileageKm: Int,
    city: String,
    fuelType: String,
    bodyType: String,
    phone: String,
    description: String,
    pickedImageUri: Uri?,
    presetImageUrl: String?
  ): Result<CarListing> {
    val ownerId = getDeviceOwnerId()
    val id = "car-${UUID.randomUUID().toString().take(12)}"
    val createdAt = System.currentTimeMillis()
    val fallbackUrl =
      presetImageUrl?.takeIf { it.isNotBlank() }
        ?: "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=900&q=85"

    val finalImageUrl: String =
      if (pickedImageUri != null) {
        if (remote.isConfigured) {
          val uploadResult = remote.uploadCarImage(appContext, pickedImageUri, id)
          uploadResult.getOrElse { persistImageLocally(pickedImageUri, id) ?: fallbackUrl }
        } else {
          persistImageLocally(pickedImageUri, id) ?: fallbackUrl
        }
      } else {
        fallbackUrl
      }

    val entity =
      CarListingEntity(
        id = id,
        make = make.trim(),
        model = model.trim(),
        year = year,
        priceUsd = priceUsd,
        mileageKm = mileageKm,
        city = city.trim(),
        fuelType = fuelType.trim(),
        bodyType = bodyType.trim(),
        phone = phone.trim(),
        description =
          description.trim().ifBlank {
            "Well maintained vehicle available for immediate viewing."
          },
        imageUrl = finalImageUrl,
        sponsored = false,
        ownerId = ownerId,
        createdAt = createdAt
      )

    dao.upsertListing(entity)

    if (remote.isConfigured) {
      val remoteResult = remote.insertCarListing(entity.toSupabaseDto())
      remoteResult.fold(
        onSuccess = { saved ->
          dao.upsertListing(saved.toEntity())
          _syncStatus.value = CloudSyncStatus.CONNECTED
          _syncMessage.value = null
          return Result.success(saved.toEntity().toDomain(ownerId))
        },
        onFailure = { err ->
          _syncStatus.value = CloudSyncStatus.ERROR
          _syncMessage.value = err.message
        }
      )
    }
    return Result.success(entity.toDomain(ownerId))
  }

  suspend fun deleteUserListing(carId: String): Result<Unit> {
    val ownerId = getDeviceOwnerId()
    dao.deleteListingById(carId)
    dao.removeFavorite(carId)
    if (remote.isConfigured) {
      val res = remote.deleteCarListing(carId, ownerId)
      if (res.isFailure) {
        _syncMessage.value = res.exceptionOrNull()?.message
      }
    }
    return Result.success(Unit)
  }

  suspend fun toggleFavorite(carId: String): Boolean {
    return if (dao.isFavorite(carId)) {
      dao.removeFavorite(carId)
      false
    } else {
      dao.addFavorite(FavoriteEntity(carId = carId))
      true
    }
  }

  private suspend fun persistImageLocally(uri: Uri, carId: String): String? =
    withContext(Dispatchers.IO) {
      runCatching {
          val dir = File(appContext.filesDir, "car_photos").apply { mkdirs() }
          val outFile = File(dir, "$carId.jpg")
          appContext.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
          }
          outFile.toURI().toString()
        }
        .getOrNull()
    }
}
