package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
  @Query("SELECT * FROM car_listings ORDER BY createdAt DESC")
  fun observeAllListings(): Flow<List<CarListingEntity>>

  @Query("SELECT COUNT(*) FROM car_listings")
  suspend fun countListings(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertListings(items: List<CarListingEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertListing(item: CarListingEntity)

  @Query("DELETE FROM car_listings WHERE id = :id")
  suspend fun deleteListingById(id: String)

  @Query("DELETE FROM car_listings WHERE ownerId != :localOwnerId AND id NOT IN (:remoteIds)")
  suspend fun pruneRemovedRemoteListings(localOwnerId: String, remoteIds: List<String>)

  @Query("SELECT carId FROM favorites ORDER BY savedAt DESC")
  fun observeFavoriteIds(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addFavorite(favorite: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE carId = :carId")
  suspend fun removeFavorite(carId: String)

  @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE carId = :carId)")
  suspend fun isFavorite(carId: String): Boolean
}
