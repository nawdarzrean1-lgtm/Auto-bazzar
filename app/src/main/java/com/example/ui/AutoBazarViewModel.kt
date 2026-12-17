package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CarRepository
import com.example.model.AppLanguage
import com.example.model.BrandFilter
import com.example.model.CarListing
import com.example.model.CloudSyncStatus
import com.example.model.FilterState
import com.example.model.FuelType
import com.example.model.MainTab
import com.example.model.Showroom
import com.example.model.SortOption
import com.example.model.TopCategory
import com.example.model.WalkthroughVideo
import com.example.ui.i18n.AppStrings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AutoBazarUiState(
  val language: AppLanguage = AppLanguage.EN,
  val activeTab: MainTab = MainTab.BROWSE,
  val activeCategory: TopCategory = TopCategory.ALL_CARS,
  val filterState: FilterState = FilterState(),
  val allListings: List<CarListing> = emptyList(),
  val filteredListings: List<CarListing> = emptyList(),
  val favoriteIds: Set<String> = emptySet(),
  val favoriteListings: List<CarListing> = emptyList(),
  val myListings: List<CarListing> = emptyList(),
  val syncStatus: CloudSyncStatus = CloudSyncStatus.SYNCING,
  val syncMessage: String? = null,
  val isSupabaseConfigured: Boolean = false,
  val isPublishing: Boolean = false,
  val selectedCarForDetail: CarListing? = null,
  val showUploadSheet: Boolean = false,
  val showFilterSheet: Boolean = false,
  val showNotificationsSheet: Boolean = false
)

class AutoBazarViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = CarRepository(application.applicationContext)

  private val activeTabFlow = MutableStateFlow(MainTab.BROWSE)
  private val activeCategoryFlow = MutableStateFlow(TopCategory.ALL_CARS)
  private val filterStateFlow = MutableStateFlow(FilterState())
  private val selectedCarFlow = MutableStateFlow<CarListing?>(null)
  private val showUploadSheetFlow = MutableStateFlow(false)
  private val showFilterSheetFlow = MutableStateFlow(false)
  private val showNotificationsSheetFlow = MutableStateFlow(false)
  private val isPublishingFlow = MutableStateFlow(false)

  private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

  private val deviceOwnerIdFlow = flow { emit(repository.getDeviceOwnerId()) }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  private val listingsFlow =
    deviceOwnerIdFlow.flatMapLatest { ownerId -> repository.observeListings(ownerId) }

  private val coreDataFlow =
    combine(
      repository.languageFlow,
      listingsFlow,
      repository.favoriteIdsFlow,
      filterStateFlow,
      repository.syncStatus
    ) { language, listings, favoriteIds, filter, syncStatus ->
      CoreDataBundle(language, listings, favoriteIds, filter, syncStatus)
    }

  private val modalStateFlow =
    combine(
      activeTabFlow,
      activeCategoryFlow,
      selectedCarFlow,
      showUploadSheetFlow,
      showFilterSheetFlow
    ) { tab, category, selectedCar, showUpload, showFilter ->
      ModalStateBundle(tab, category, selectedCar, showUpload, showFilter)
    }

  val uiState: StateFlow<AutoBazarUiState> =
    combine(
        coreDataFlow,
        modalStateFlow,
        showNotificationsSheetFlow,
        isPublishingFlow,
        repository.syncMessage
      ) { core, modals, showNotifications, isPublishing, syncMessage ->
        val filtered = applyFiltersAndSort(core.listings, core.filter, modals.category)
        val favorites = core.listings.filter { core.favoriteIds.contains(it.id) }
        val mine = core.listings.filter { it.isUserUpload }
        AutoBazarUiState(
          language = core.language,
          activeTab = modals.tab,
          activeCategory = modals.category,
          filterState = core.filter,
          allListings = core.listings,
          filteredListings = filtered,
          favoriteIds = core.favoriteIds,
          favoriteListings = favorites,
          myListings = mine,
          syncStatus = core.syncStatus,
          syncMessage = syncMessage,
          isSupabaseConfigured = repository.isSupabaseConfigured,
          isPublishing = isPublishing,
          selectedCarForDetail = modals.selectedCar,
          showUploadSheet = modals.showUpload,
          showFilterSheet = modals.showFilter,
          showNotificationsSheet = showNotifications
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AutoBazarUiState()
      )

  val showrooms: List<Showroom> =
    listOf(
      Showroom("Cihan Motors", "جیهان مۆتۆرز", "C", "Toyota", 0xFFE11D48),
      Showroom("GEELY Iraq", "Official Dealer", "G", "Geely", 0xFF2563EB),
      Showroom("BrightCastle", "برایت کاسڵ", "B", "Mercedes", 0xFF1E293B),
      Showroom("Zryan Imports", "US Clean Title", "Z", "Ford", 0xFF0F172A),
      Showroom("Erbil Bavarian", "M Performance", "M", "BMW", 0xFF1D4ED8),
      Showroom("NIM Motors", "Kia & Hyundai", "K", "Kia", 0xFF059669)
    )

  val brandFilters: List<BrandFilter> =
    listOf(
      BrandFilter("ALL", "All", "ALL"),
      BrandFilter("Toyota", "Toyota", "TY"),
      BrandFilter("BMW", "BMW", "BMW"),
      BrandFilter("Mercedes", "Mercedes", "MB"),
      BrandFilter("Ford", "Ford", "FD"),
      BrandFilter("Nissan", "Nissan", "NS"),
      BrandFilter("Kia", "Kia", "KIA"),
      BrandFilter("Hyundai", "Hyundai", "HY"),
      BrandFilter("Lexus", "Lexus", "LX"),
      BrandFilter("Audi", "Audi", "AU"),
      BrandFilter("Land Rover", "Land Rover", "LR"),
      BrandFilter("Dodge", "Dodge", "DG"),
      BrandFilter("Chevrolet", "Chevrolet", "CH"),
      BrandFilter("Volkswagen", "VW", "VW"),
      BrandFilter("Geely", "Geely", "GL")
    )

  val cities: List<String> = listOf("ALL", "Erbil", "Sulaymaniyah", "Duhok", "Kirkuk", "Baghdad")

  val walkthroughVideos: List<WalkthroughVideo> =
    listOf(
      WalkthroughVideo(
        id = "vid-bmw-m5",
        title = "2023 BMW M5 Competition — Full Tour",
        city = "Erbil",
        viewsLabel = "14.2k views",
        duration = "03:45",
        thumbnailUrl =
          "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=900&q=85",
        linkedCarId = "seed-bmw-m5-2023"
      ),
      WalkthroughVideo(
        id = "vid-camry-xse",
        title = "2024 Toyota Camry XSE — Cihan Showroom Walkaround",
        city = "Sulaymaniyah",
        viewsLabel = "9.8k views",
        duration = "02:50",
        thumbnailUrl =
          "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=900&q=85",
        linkedCarId = "seed-toyota-camry-2024"
      ),
      WalkthroughVideo(
        id = "vid-landcruiser",
        title = "2023 Toyota Land Cruiser GXR — Desert & Highway Test",
        city = "Erbil",
        viewsLabel = "19.4k views",
        duration = "04:30",
        thumbnailUrl =
          "https://images.unsplash.com/photo-1594502184342-2e12f877aa73?auto=format&fit=crop&w=900&q=85",
        linkedCarId = "seed-toyota-landcruiser-2023"
      ),
      WalkthroughVideo(
        id = "vid-audi-rs7",
        title = "2022 Audi RS7 Sportback — Exhaust & Interior",
        city = "Duhok",
        viewsLabel = "11.6k views",
        duration = "03:18",
        thumbnailUrl =
          "https://images.unsplash.com/photo-1603584173870-7f23fdae1b7a?auto=format&fit=crop&w=900&q=85",
        linkedCarId = "seed-audi-rs7-2022"
      )
    )

  init {
    viewModelScope.launch { repository.initializeAndSync() }
  }

  fun toggleLanguage() {
    val next = if (uiState.value.language == AppLanguage.EN) AppLanguage.KU else AppLanguage.EN
    viewModelScope.launch { repository.setLanguage(next) }
  }

  fun selectMainTab(tab: MainTab) {
    activeTabFlow.value = tab
  }

  fun selectTopCategory(category: TopCategory) {
    activeCategoryFlow.value = category
    activeTabFlow.value = MainTab.BROWSE
  }

  fun updateSearchQuery(query: String) {
    filterStateFlow.value = filterStateFlow.value.copy(searchQuery = query)
  }

  fun selectBrand(brandId: String) {
    filterStateFlow.value = filterStateFlow.value.copy(selectedBrand = brandId)
  }

  fun filterByShowroomMake(make: String) {
    activeCategoryFlow.value = TopCategory.ALL_CARS
    filterStateFlow.value =
      filterStateFlow.value.copy(selectedBrand = make, searchQuery = "")
  }

  fun selectCity(city: String) {
    filterStateFlow.value = filterStateFlow.value.copy(selectedCity = city)
  }

  fun selectSort(sortOption: SortOption) {
    filterStateFlow.value = filterStateFlow.value.copy(sortOption = sortOption)
  }

  fun applyAdvancedFilters(
    minYear: Int?,
    maxYear: Int?,
    maxPriceUsd: Int?,
    maxMileageKm: Int?,
    fuelType: FuelType
  ) {
    filterStateFlow.value =
      filterStateFlow.value.copy(
        minYear = minYear,
        maxYear = maxYear,
        maxPriceUsd = maxPriceUsd,
        maxMileageKm = maxMileageKm,
        fuelType = fuelType
      )
    showFilterSheetFlow.value = false
  }

  fun resetAllFilters() {
    activeCategoryFlow.value = TopCategory.ALL_CARS
    filterStateFlow.value = FilterState()
  }

  fun openUploadSheet() {
    showUploadSheetFlow.value = true
  }

  fun closeUploadSheet() {
    showUploadSheetFlow.value = false
  }

  fun openFilterSheet() {
    showFilterSheetFlow.value = true
  }

  fun closeFilterSheet() {
    showFilterSheetFlow.value = false
  }

  fun openNotificationsSheet() {
    showNotificationsSheetFlow.value = true
  }

  fun closeNotificationsSheet() {
    showNotificationsSheetFlow.value = false
  }

  fun openCarDetail(car: CarListing) {
    selectedCarFlow.value = car
  }

  fun openCarDetailById(carId: String) {
    uiState.value.allListings.firstOrNull { it.id == carId }?.let { selectedCarFlow.value = it }
  }

  fun closeCarDetail() {
    selectedCarFlow.value = null
  }

  fun toggleFavorite(carId: String) {
    val strings = AppStrings.forLanguage(uiState.value.language)
    viewModelScope.launch {
      val added = repository.toggleFavorite(carId)
      _toastEvents.tryEmit(if (added) strings.savedToFavorites else strings.removedFromFavorites)
    }
  }

  fun publishCarListing(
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
  ) {
    val strings = AppStrings.forLanguage(uiState.value.language)
    viewModelScope.launch {
      isPublishingFlow.value = true
      val result =
        repository.publishCarListing(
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
          pickedImageUri = pickedImageUri,
          presetImageUrl = presetImageUrl
        )
      isPublishingFlow.value = false
      result.fold(
        onSuccess = {
          showUploadSheetFlow.value = false
          activeCategoryFlow.value = TopCategory.ALL_CARS
          activeTabFlow.value = MainTab.BROWSE
          _toastEvents.tryEmit(strings.listingPublished)
        },
        onFailure = { err -> _toastEvents.tryEmit(err.message ?: "Failed to publish listing") }
      )
    }
  }

  fun deleteUserListing(carId: String) {
    val strings = AppStrings.forLanguage(uiState.value.language)
    viewModelScope.launch {
      repository.deleteUserListing(carId)
      if (selectedCarFlow.value?.id == carId) {
        selectedCarFlow.value = null
      }
      _toastEvents.tryEmit(strings.listingDeleted)
    }
  }

  fun refreshListings() {
    viewModelScope.launch { repository.refreshFromSupabase() }
  }

  private fun applyFiltersAndSort(
    listings: List<CarListing>,
    filter: FilterState,
    category: TopCategory
  ): List<CarListing> {
    val q = filter.searchQuery.trim().lowercase()
    val filtered =
      listings.filter { car ->
        val matchesCategory =
          category.bodyTypeFilter == null ||
            car.bodyType.equals(category.bodyTypeFilter, ignoreCase = true)
        val matchesSearch =
          q.isEmpty() ||
            "${car.make} ${car.model} ${car.year} ${car.city} ${car.fuelType} ${car.bodyType} ${car.description}"
              .lowercase()
              .contains(q)
        val matchesBrand =
          filter.selectedBrand == "ALL" ||
            car.make.equals(filter.selectedBrand, ignoreCase = true)
        val matchesCity =
          filter.selectedCity == "ALL" || car.city.equals(filter.selectedCity, ignoreCase = true)
        val matchesMinYear = filter.minYear == null || car.year >= filter.minYear
        val matchesMaxYear = filter.maxYear == null || car.year <= filter.maxYear
        val matchesMaxPrice = filter.maxPriceUsd == null || car.priceUsd <= filter.maxPriceUsd
        val matchesMaxMileage =
          filter.maxMileageKm == null || car.mileageKm <= filter.maxMileageKm
        val matchesFuel =
          filter.fuelType == FuelType.ALL ||
            car.fuelType.equals(filter.fuelType.id, ignoreCase = true)
        matchesCategory &&
          matchesSearch &&
          matchesBrand &&
          matchesCity &&
          matchesMinYear &&
          matchesMaxYear &&
          matchesMaxPrice &&
          matchesMaxMileage &&
          matchesFuel
      }

    return when (filter.sortOption) {
      SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
      SortOption.LOWEST_PRICE -> filtered.sortedBy { it.priceUsd }
      SortOption.HIGHEST_PRICE -> filtered.sortedByDescending { it.priceUsd }
      SortOption.LOWEST_MILEAGE -> filtered.sortedBy { it.mileageKm }
    }
  }

  private data class CoreDataBundle(
    val language: AppLanguage,
    val listings: List<CarListing>,
    val favoriteIds: Set<String>,
    val filter: FilterState,
    val syncStatus: CloudSyncStatus
  )

  private data class ModalStateBundle(
    val tab: MainTab,
    val category: TopCategory,
    val selectedCar: CarListing?,
    val showUpload: Boolean,
    val showFilter: Boolean
  )
}
