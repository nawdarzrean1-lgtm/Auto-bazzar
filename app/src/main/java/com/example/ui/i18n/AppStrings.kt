package com.example.ui.i18n

import com.example.model.AppLanguage
import com.example.model.CarBodyType
import com.example.model.FuelType
import com.example.model.SortOption

data class AppStrings(
  val brandPrefix: String,
  val brandSuffix: String,
  val langToggleLabel: String,
  val catAllCars: String,
  val catSuv: String,
  val catSedan: String,
  val catLuxury: String,
  val searchPlaceholder: String,
  val bannerTitle: String,
  val bannerSubtitle: String,
  val bannerButton: String,
  val featuredShowrooms: String,
  val brandsTitle: String,
  val seeAll: String,
  val allBrands: String,
  val filterLabel: String,
  val sortLabel: String,
  val cityLabel: String,
  val sortNewest: String,
  val sortLowestPrice: String,
  val sortHighestPrice: String,
  val sortLowestMileage: String,
  val cityAll: String,
  val carsAvailableSuffix: String,
  val resetFilters: String,
  val noResultsTitle: String,
  val noResultsSub: String,
  val navBrowse: String,
  val navVideos: String,
  val navFavorites: String,
  val navProfile: String,
  val noFavTitle: String,
  val noFavSub: String,
  val profileSellerTitle: String,
  val profileSubPrefix: String,
  val myUploadsLabel: String,
  val sellShort: String,
  val myListingsTitle: String,
  val noUploadsTitle: String,
  val noUploadsSub: String,
  val uploadModalTitle: String,
  val uploadModalSub: String,
  val uploadPhotoLabel: String,
  val uploadPhotoTap: String,
  val uploadPhotoHint: String,
  val orPickPreset: String,
  val fieldMake: String,
  val fieldModel: String,
  val fieldModelHint: String,
  val fieldYear: String,
  val fieldPrice: String,
  val fieldMileage: String,
  val fieldFuel: String,
  val fieldBodyType: String,
  val fieldCity: String,
  val fieldPhone: String,
  val fieldDesc: String,
  val fieldDescHint: String,
  val publishBtn: String,
  val publishingBtn: String,
  val filterSheetTitle: String,
  val maxPriceLabel: String,
  val minYearLabel: String,
  val maxYearLabel: String,
  val maxMileageLabel: String,
  val fuelTypeLabel: String,
  val applyBtn: String,
  val sponsoredBadge: String,
  val yourListingBadge: String,
  val kmUnit: String,
  val callSeller: String,
  val whatsapp: String,
  val deleteListing: String,
  val videosTitle: String,
  val videosSubtitle: String,
  val watchWalkthrough: String,
  val savedToFavorites: String,
  val removedFromFavorites: String,
  val listingPublished: String,
  val listingDeleted: String,
  val notificationsTitle: String,
  val notificationsEmpty: String,
  val cloudSyncTitle: String,
  val cloudConnected: String,
  val cloudSyncing: String,
  val cloudLocalHint: String,
  val cloudErrorHint: String,
  val refreshListings: String,
  val validationMissingFields: String
) {
  fun localizedCity(city: String): String {
    if (city == "ALL") return cityAll
    return if (this === KurdishStrings) {
      when (city) {
        "Erbil" -> "هەولێر"
        "Sulaymaniyah" -> "سلێمانی"
        "Duhok" -> "دهۆک"
        "Kirkuk" -> "کەرکووک"
        "Baghdad" -> "بەغدا"
        else -> city
      }
    } else city
  }

  fun localizedFuel(fuel: String): String {
    return if (this === KurdishStrings) {
      when (fuel) {
        "ALL" -> allBrands
        "Petrol" -> "بەنزین"
        "Hybrid" -> "هایبرید"
        "Electric" -> "کارەبایی"
        "Diesel" -> "گاز"
        else -> fuel
      }
    } else {
      if (fuel == "ALL") allBrands else fuel
    }
  }

  fun localizedFuel(fuelType: FuelType): String = localizedFuel(fuelType.id)

  fun localizedBodyType(bodyType: String): String {
    return if (this === KurdishStrings) {
      when (bodyType) {
        "SUV" -> "ئێس یوو ڤی"
        "Sedan" -> "سیدان"
        "Luxury" -> "لوکس"
        "Pickup" -> "پیکاپ"
        else -> bodyType
      }
    } else {
      bodyType
    }
  }

  fun localizedBodyType(bodyType: CarBodyType): String = localizedBodyType(bodyType.id)

  fun localizedSort(sortOption: SortOption): String =
    when (sortOption) {
      SortOption.NEWEST -> sortNewest
      SortOption.LOWEST_PRICE -> sortLowestPrice
      SortOption.HIGHEST_PRICE -> sortHighestPrice
      SortOption.LOWEST_MILEAGE -> sortLowestMileage
    }

  companion object {
    fun forLanguage(language: AppLanguage): AppStrings =
      when (language) {
        AppLanguage.EN -> EnglishStrings
        AppLanguage.KU -> KurdishStrings
      }
  }
}

val EnglishStrings =
  AppStrings(
    brandPrefix = "Auto",
    brandSuffix = "Bazar",
    langToggleLabel = "کوردی / EN",
    catAllCars = "All Cars",
    catSuv = "SUV & 4x4",
    catSedan = "Sedan",
    catLuxury = "Luxury & Sport",
    searchPlaceholder = "Search Toyota, BMW, Mercedes, Kia...",
    bannerTitle = "Sell your car in minutes!",
    bannerSubtitle = "Reach thousands of buyers across Iraq & Kurdistan",
    bannerButton = "Start Selling",
    featuredShowrooms = "Featured Showrooms",
    brandsTitle = "All Car Brands",
    seeAll = "See all",
    allBrands = "All",
    filterLabel = "Filter",
    sortLabel = "Sort",
    cityLabel = "City",
    sortNewest = "Newest",
    sortLowestPrice = "Lowest Price",
    sortHighestPrice = "Highest Price",
    sortLowestMileage = "Lowest Mileage",
    cityAll = "All Cities",
    carsAvailableSuffix = "cars available",
    resetFilters = "Reset filters",
    noResultsTitle = "No matching cars found",
    noResultsSub = "Try clearing your search or adjusting city, brand, and filter criteria.",
    navBrowse = "Browse",
    navVideos = "Videos",
    navFavorites = "Favorites",
    navProfile = "Profile",
    noFavTitle = "No saved cars yet",
    noFavSub = "Tap the heart button on any listing to save it here.",
    profileSellerTitle = "My AutoBazar Garage",
    profileSubPrefix = "Kurdistan & Iraq",
    myUploadsLabel = "uploaded cars",
    sellShort = "Sell",
    myListingsTitle = "My Uploaded Listings",
    noUploadsTitle = "You haven't uploaded any cars yet",
    noUploadsSub = "List your car in seconds and reach buyers across Iraq & Kurdistan.",
    uploadModalTitle = "Sell Your Car",
    uploadModalSub = "Upload a photo and publish immediately",
    uploadPhotoLabel = "Car Photo",
    uploadPhotoTap = "Tap to pick a car photo",
    uploadPhotoHint = "Zero-permission Photo Picker (JPG / PNG)",
    orPickPreset = "Or quick sample:",
    fieldMake = "Make",
    fieldModel = "Model & Trim",
    fieldModelHint = "e.g. Camry XSE",
    fieldYear = "Year",
    fieldPrice = "Price ($)",
    fieldMileage = "Mileage (km)",
    fieldFuel = "Fuel Type",
    fieldBodyType = "Body Type",
    fieldCity = "City",
    fieldPhone = "Seller Phone",
    fieldDesc = "Condition & Description",
    fieldDescHint = "Clean title, zero paint, GCC or US spec, service history...",
    publishBtn = "Publish Car Listing",
    publishingBtn = "Publishing...",
    filterSheetTitle = "Filters",
    maxPriceLabel = "Maximum Price (USD)",
    minYearLabel = "Minimum Year",
    maxYearLabel = "Maximum Year",
    maxMileageLabel = "Maximum Mileage (km)",
    fuelTypeLabel = "Fuel Type",
    applyBtn = "Apply Filters",
    sponsoredBadge = "Sponsored",
    yourListingBadge = "Your Listing",
    kmUnit = "km",
    callSeller = "Call Seller",
    whatsapp = "WhatsApp",
    deleteListing = "Delete",
    videosTitle = "Car Walkthrough Videos",
    videosSubtitle = "Showroom tours & inspection clips across Erbil & Sulaymaniyah",
    watchWalkthrough = "Open Featured Car",
    savedToFavorites = "Saved to Favorites",
    removedFromFavorites = "Removed from Favorites",
    listingPublished = "Your car is now live in the marketplace!",
    listingDeleted = "Listing removed",
    notificationsTitle = "Marketplace Updates",
    notificationsEmpty = "You're all caught up! New cars across Erbil, Sulaymaniyah, Duhok, Kirkuk & Baghdad appear here.",
    cloudSyncTitle = "Supabase Cloud Database",
    cloudConnected = "Connected & synced live across all users",
    cloudSyncing = "Syncing with Supabase...",
    cloudLocalHint =
      "Running with local Room database. Add SUPABASE_URL and SUPABASE_ANON_KEY in Secrets to enable global cloud sync & Storage.",
    cloudErrorHint = "Offline cache active — tap Sync to retry Supabase connection.",
    refreshListings = "Sync Now",
    validationMissingFields = "Please fill in model, year, price, mileage, and phone number."
  )

val KurdishStrings =
  AppStrings(
    brandPrefix = "ئۆتۆ",
    brandSuffix = "بازاڕ",
    langToggleLabel = "EN / کوردی",
    catAllCars = "هەموو ئۆتۆمبێلەکان",
    catSuv = "ئێس یوو ڤی",
    catSedan = "سیدان",
    catLuxury = "لوکس و سپۆرت",
    searchPlaceholder = "بگەڕێ بۆ تۆیۆتا، بی ئێم، میرسیدس، کیا...",
    bannerTitle = "ئۆتۆمبێلەکەت لە چەند خولەکێکدا بفرۆشە!",
    bannerSubtitle = "گەیشتن بە هەزاران کڕیار لە سەرانسەری عێراق و کوردستان",
    bannerButton = "دەست بکە بە فرۆشتن",
    featuredShowrooms = "پێشانگا تایبەتەکان",
    brandsTitle = "هەموو مارکەکان",
    seeAll = "بینینی هەموو",
    allBrands = "هەموو",
    filterLabel = "فلتەر",
    sortLabel = "ڕیزبەندی",
    cityLabel = "شار",
    sortNewest = "نوێترین",
    sortLowestPrice = "کەمترین نرخ",
    sortHighestPrice = "زۆرترین نرخ",
    sortLowestMileage = "کەمترین کم",
    cityAll = "هەموو شارەکان",
    carsAvailableSuffix = "ئۆتۆمبێل بەردەستە",
    resetFilters = "پاککردنەوەی فلتەر",
    noResultsTitle = "هیچ ئۆتۆمبێلێک نەدۆزرایەوە",
    noResultsSub = "گەڕانەکەت یان فلتەری شار و مارکە بگۆڕە بۆ بینینی ئەنجامی تر.",
    navBrowse = "گەڕان",
    navVideos = "ڤیدیۆکان",
    navFavorites = "دڵخوازەکان",
    navProfile = "پرۆفایل",
    noFavTitle = "هیچ ئۆتۆمبێلێکی دڵخواز نییە",
    noFavSub = "دەست بنێ بە ئایکۆنی دڵ لەسەر هەر ئۆتۆمبێلێک بۆ پاشەکەوتکردن.",
    profileSellerTitle = "گەراجی ئۆتۆبازاڕم",
    profileSubPrefix = "کوردستان و عێراق",
    myUploadsLabel = "ئۆتۆمبێلی زیادکراو",
    sellShort = "فرۆشتن",
    myListingsTitle = "ڕیکلامەکانم",
    noUploadsTitle = "هێشتا هیچ ئۆتۆمبێلت زیاد نەکردووە",
    noUploadsSub = "لە چەند چرکەیەکدا ئۆتۆمبێلەکەت دابنێ بۆ فرۆشتن.",
    uploadModalTitle = "فرۆشتنی ئۆتۆمبێل",
    uploadModalSub = "وێنە باربکە و دەستبەجێ بڵاوی بکەرەوە",
    uploadPhotoLabel = "وێنەی ئۆتۆمبێل",
    uploadPhotoTap = "دەست بنێ بۆ هەڵبژاردنی وێنە",
    uploadPhotoHint = "هەڵبژاردنی وێنەی سەلامەت (JPG / PNG)",
    orPickPreset = "یان نموونەیەک هەڵبژێرە:",
    fieldMake = "مارکە",
    fieldModel = "مۆدێل و جۆر",
    fieldModelHint = "نموونە: Camry XSE",
    fieldYear = "ساڵ",
    fieldPrice = "نرخ ($)",
    fieldMileage = "ڕۆیشتوو (کم)",
    fieldFuel = "جۆری سووتەمەنی",
    fieldBodyType = "جۆری ئۆتۆمبێل",
    fieldCity = "شار",
    fieldPhone = "ژمارەی مۆبایل",
    fieldDesc = "دۆخ و زانیاری زیاتر",
    fieldDescHint = "بێ بۆیاخ، مواسەفاتی کەنداوی یان ئەمریکی...",
    publishBtn = "بڵاوکردنەوەی ڕیکلام",
    publishingBtn = "بڵاودەکرێتەوە...",
    filterSheetTitle = "فلتەرەکان",
    maxPriceLabel = "زۆرترین نرخ ($)",
    minYearLabel = "کەمترین ساڵ",
    maxYearLabel = "زۆرترین ساڵ",
    maxMileageLabel = "زۆرترین کم",
    fuelTypeLabel = "جۆری سووتەمەنی",
    applyBtn = "جێبەجێکردن",
    sponsoredBadge = "سپۆنسەر",
    yourListingBadge = "ڕیکلامی تۆ",
    kmUnit = "کم",
    callSeller = "پەیوەندی",
    whatsapp = "واتسئاپ",
    deleteListing = "سڕینەوە",
    videosTitle = "ڤیدیۆی ئۆتۆمبێلەکان",
    videosSubtitle = "گەشتی پێشانگا و پشکنین لە هەولێر و سلێمانی",
    watchWalkthrough = "کردنەوەی ئۆتۆمبێل",
    savedToFavorites = "زیادکرا بۆ دڵخوازەکان",
    removedFromFavorites = "لابرا لە دڵخوازەکان",
    listingPublished = "ئۆتۆمبێلەکەت بە سەرکەوتوویی بڵاوکرایەوە!",
    listingDeleted = "ڕیکلامەکە سڕایەوە",
    notificationsTitle = "نوێکاریەکانی بازاڕ",
    notificationsEmpty = "ئۆتۆمبێلە نوێیەکان لە هەولێر، سلێمانی، دهۆک، کەرکووک و بەغدا لێرە دەردەکەون.",
    cloudSyncTitle = "بنکەدراوەی هەوری Supabase",
    cloudConnected = "پەیوەستە و هەموو بەکارهێنەران ڕاستەوخۆ دەیبینن",
    cloudSyncing = "هاوکاتکردن لەگەڵ Supabase...",
    cloudLocalHint =
      "ئێستا بنکەدراوەی ناوخۆیی Room بەکاردێت. بۆ چالاککردنی هەور SUPABASE_URL و SUPABASE_ANON_KEY لە Secrets دابنێ.",
    cloudErrorHint = "کاشی ناوخۆیی کارایە — دووبارە هەوڵبدە.",
    refreshListings = "هاوکاتکردن",
    validationMissingFields = "تکایە مۆدێل، ساڵ، نرخ، کم و ژمارەی مۆبایل بنووسە."
  )
