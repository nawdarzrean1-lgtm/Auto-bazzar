package com.example.model

enum class AppLanguage(val code: String, val isRtl: Boolean) {
  EN("en", false),
  KU("ku", true)
}

enum class MainTab {
  BROWSE,
  VIDEOS,
  FAVORITES,
  PROFILE
}

enum class TopCategory(val bodyTypeFilter: String?) {
  ALL_CARS(null),
  SUV("SUV"),
  SEDAN("Sedan"),
  LUXURY("Luxury")
}

enum class SortOption(val id: String) {
  NEWEST("newest"),
  LOWEST_PRICE("price_asc"),
  HIGHEST_PRICE("price_desc"),
  LOWEST_MILEAGE("mileage_asc")
}

enum class FuelType(val id: String) {
  ALL("ALL"),
  PETROL("Petrol"),
  HYBRID("Hybrid"),
  ELECTRIC("Electric"),
  DIESEL("Diesel")
}

enum class CarBodyType(val id: String) {
  SUV("SUV"),
  SEDAN("Sedan"),
  LUXURY("Luxury"),
  PICKUP("Pickup")
}

data class CarListing(
  val id: String,
  val make: String,
  val model: String,
  val year: Int,
  val priceUsd: Int,
  val mileageKm: Int,
  val city: String,
  val fuelType: String,
  val bodyType: String,
  val phone: String,
  val description: String,
  val imageUrl: String,
  val sponsored: Boolean,
  val ownerId: String,
  val createdAt: Long,
  val isUserUpload: Boolean
)

data class BrandFilter(
  val id: String,
  val displayName: String,
  val badgeCode: String
)

data class Showroom(
  val name: String,
  val subtitle: String,
  val monogram: String,
  val searchMake: String,
  val accentHex: Long
)

data class WalkthroughVideo(
  val id: String,
  val title: String,
  val city: String,
  val viewsLabel: String,
  val duration: String,
  val thumbnailUrl: String,
  val linkedCarId: String
)

data class FilterState(
  val searchQuery: String = "",
  val selectedBrand: String = "ALL",
  val selectedCity: String = "ALL",
  val sortOption: SortOption = SortOption.NEWEST,
  val minYear: Int? = null,
  val maxYear: Int? = null,
  val maxPriceUsd: Int? = null,
  val maxMileageKm: Int? = null,
  val fuelType: FuelType = FuelType.ALL
) {
  val hasAdvancedFilters: Boolean
    get() = minYear != null || maxYear != null || maxPriceUsd != null || maxMileageKm != null || fuelType != FuelType.ALL

  val hasAnyActiveFilter: Boolean
    get() = searchQuery.isNotBlank() || selectedBrand != "ALL" || selectedCity != "ALL" || hasAdvancedFilters
}

enum class CloudSyncStatus {
  LOCAL_ONLY_NEEDS_SECRETS,
  SYNCING,
  CONNECTED,
  ERROR
}
