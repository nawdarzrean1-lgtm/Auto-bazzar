package com.example.data.remote

import com.example.data.local.CarListingEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupabaseCarDto(
  @Json(name = "id") val id: String,
  @Json(name = "make") val make: String,
  @Json(name = "model") val model: String,
  @Json(name = "year") val year: Int,
  @Json(name = "price_usd") val priceUsd: Int,
  @Json(name = "mileage_km") val mileageKm: Int,
  @Json(name = "city") val city: String,
  @Json(name = "fuel_type") val fuelType: String = "Petrol",
  @Json(name = "body_type") val bodyType: String = "Sedan",
  @Json(name = "phone") val phone: String,
  @Json(name = "description") val description: String = "",
  @Json(name = "image_url") val imageUrl: String,
  @Json(name = "sponsored") val sponsored: Boolean = false,
  @Json(name = "owner_id") val ownerId: String = "",
  @Json(name = "created_at") val createdAt: Long = System.currentTimeMillis()
) {
  fun toEntity(): CarListingEntity =
    CarListingEntity(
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
      createdAt = createdAt
    )
}

fun CarListingEntity.toSupabaseDto(): SupabaseCarDto =
  SupabaseCarDto(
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
    createdAt = createdAt
  )
