package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CarListing

@Entity(tableName = "car_listings")
data class CarListingEntity(
  @PrimaryKey val id: String,
  val make: String,
  val model: String,
  val year: Int,
  val priceUsd: Int,
  val mileageKm: Int,
  val city: String,
  val fuelType: String,
  val bodyType: String = "Sedan",
  val phone: String,
  val description: String,
  val imageUrl: String,
  val sponsored: Boolean,
  val ownerId: String,
  val createdAt: Long
) {
  fun toDomain(currentDeviceOwnerId: String): CarListing =
    CarListing(
      id = id,
      make = make,
      model = model,
      year = year,
      priceUsd = priceUsd,
      mileageKm = mileageKm,
      city = city,
      fuelType = fuelType,
      bodyType = bodyType,
      phone = phone,
      description = description,
      imageUrl = imageUrl,
      sponsored = sponsored,
      ownerId = ownerId,
      createdAt = createdAt,
      isUserUpload = ownerId == currentDeviceOwnerId
    )
}

@Entity(tableName = "favorites")
data class FavoriteEntity(
  @PrimaryKey val carId: String,
  val savedAt: Long = System.currentTimeMillis()
)
