package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.ui.AutoBazarViewModel
import com.example.ui.components.AutoBazarBottomNavBar
import com.example.ui.components.AutoBazarTopHeader
import com.example.ui.i18n.AppStrings
import com.example.ui.modals.CarDetailSheet
import com.example.ui.modals.FilterBottomSheet
import com.example.ui.modals.NotificationsSheet
import com.example.ui.modals.UploadCarSheet
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.AutoBazarTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { AutoBazarApp() }
  }
}

@Composable
fun AutoBazarApp(viewModel: AutoBazarViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = remember(uiState.language) { AppStrings.forLanguage(uiState.language) }
  val layoutDirection = if (uiState.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.toastEvents.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  // Handle back button when user is on secondary tabs
  BackHandler(enabled = uiState.activeTab != MainTab.BROWSE) {
    viewModel.selectMainTab(MainTab.BROWSE)
  }

  AutoBazarTheme(language = uiState.language) {
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          AutoBazarBottomNavBar(
            strings = strings,
            activeTab = uiState.activeTab,
            favoritesCount = uiState.favoriteIds.size,
            onSelectTab = viewModel::selectMainTab,
            onOpenUpload = viewModel::openUploadSheet
          )
        }
      ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize()) {
          AutoBazarTopHeader(
            strings = strings,
            activeCategory = uiState.activeCategory,
            searchQuery = uiState.filterState.searchQuery,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onToggleLanguage = viewModel::toggleLanguage,
            onSelectCategory = viewModel::selectTopCategory,
            onNotificationsClick = viewModel::openNotificationsSheet,
            onRefreshClick = viewModel::refreshListings,
            showSearchBar = uiState.activeTab == MainTab.BROWSE
          )

          Box(
            modifier =
              Modifier.weight(1f).padding(bottom = innerPadding.calculateBottomPadding())
          ) {
            Crossfade(targetState = uiState.activeTab, label = "main_tab_transition") { tab ->
              when (tab) {
                MainTab.BROWSE ->
                  BrowseScreen(
                    strings = strings,
                    activeCategory = uiState.activeCategory,
                    listings = uiState.filteredListings,
                    favoriteIds = uiState.favoriteIds,
                    filterState = uiState.filterState,
                    showrooms = viewModel.showrooms,
                    brands = viewModel.brandFilters,
                    cities = viewModel.cities,
                    onStartSellingClick = viewModel::openUploadSheet,
                    onShowroomClick = { showroom ->
                      viewModel.filterByShowroomMake(showroom.searchMake)
                    },
                    onBrandClick = viewModel::selectBrand,
                    onOpenFilterSheet = viewModel::openFilterSheet,
                    onSelectSort = viewModel::selectSort,
                    onSelectCity = viewModel::selectCity,
                    onResetFilters = viewModel::resetAllFilters,
                    onCarClick = viewModel::openCarDetail,
                    onToggleFavorite = viewModel::toggleFavorite
                  )

                MainTab.VIDEOS ->
                  VideosScreen(
                    strings = strings,
                    videos = viewModel.walkthroughVideos,
                    onVideoClick = { video -> viewModel.openCarDetailById(video.linkedCarId) }
                  )

                MainTab.FAVORITES ->
                  FavoritesScreen(
                    strings = strings,
                    favoriteListings = uiState.favoriteListings,
                    onCarClick = viewModel::openCarDetail,
                    onToggleFavorite = viewModel::toggleFavorite
                  )

                MainTab.PROFILE ->
                  ProfileScreen(
                    strings = strings,
                    myListings = uiState.myListings,
                    favoriteIds = uiState.favoriteIds,
                    syncStatus = uiState.syncStatus,
                    syncMessage = uiState.syncMessage,
                    onStartSellingClick = viewModel::openUploadSheet,
                    onSyncNowClick = viewModel::refreshListings,
                    onCarClick = viewModel::openCarDetail,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onDeleteListing = viewModel::deleteUserListing
                  )
              }
            }
          }
        }
      }

      if (uiState.showUploadSheet) {
        UploadCarSheet(
          strings = strings,
          isPublishing = uiState.isPublishing,
          onDismiss = viewModel::closeUploadSheet,
          onPublish = viewModel::publishCarListing
        )
      }

      if (uiState.showFilterSheet) {
        FilterBottomSheet(
          strings = strings,
          currentFilter = uiState.filterState,
          onDismiss = viewModel::closeFilterSheet,
          onReset = viewModel::resetAllFilters,
          onApply = viewModel::applyAdvancedFilters
        )
      }

      if (uiState.showNotificationsSheet) {
        NotificationsSheet(
          strings = strings,
          listingCount = uiState.allListings.size,
          onDismiss = viewModel::closeNotificationsSheet
        )
      }

      uiState.selectedCarForDetail?.let { selectedCar ->
        CarDetailSheet(
          car = selectedCar,
          strings = strings,
          isFavorite = uiState.favoriteIds.contains(selectedCar.id),
          onDismiss = viewModel::closeCarDetail,
          onToggleFavorite = { viewModel.toggleFavorite(selectedCar.id) },
          onDeleteListing = { viewModel.deleteUserListing(selectedCar.id) }
        )
      }
    }
  }
}
