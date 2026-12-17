package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.model.BrandFilter
import com.example.model.CarListing
import com.example.model.FilterState
import com.example.model.Showroom
import com.example.model.SortOption
import com.example.model.TopCategory
import com.example.ui.components.CarListingCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

@Composable
fun BrowseScreen(
  strings: AppStrings,
  activeCategory: TopCategory,
  listings: List<CarListing>,
  favoriteIds: Set<String>,
  filterState: FilterState,
  showrooms: List<Showroom>,
  brands: List<BrandFilter>,
  cities: List<String>,
  onStartSellingClick: () -> Unit,
  onShowroomClick: (Showroom) -> Unit,
  onBrandClick: (String) -> Unit,
  onOpenFilterSheet: () -> Unit,
  onSelectSort: (SortOption) -> Unit,
  onSelectCity: (String) -> Unit,
  onResetFilters: () -> Unit,
  onCarClick: (CarListing) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoColumn = maxWidth >= 640.dp
    val chunkedListings = remember(listings, isTwoColumn) {
      if (isTwoColumn) listings.chunked(2) else listings.map { listOf(it) }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      // 1. Bright Blue Hero Banner ("Sell your car in minutes!")
      item(key = "hero_banner") {
        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
          SellYourCarBanner(
            strings = strings,
            onStartSellingClick = onStartSellingClick
          )
        }
      }

      // 2. Featured Showrooms
      item(key = "showrooms") {
        Column(
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = strings.featuredShowrooms,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
          )
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(showrooms, key = { it.name }) { showroom ->
              ShowroomCard(showroom = showroom, onClick = { onShowroomClick(showroom) })
            }
          }
        }
      }

      // 3. Horizontal Scrollable Brands Row
      item(key = "brands") {
        Column(
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = strings.brandsTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = { onBrandClick("ALL") }) {
              Text(
                text = strings.seeAll,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            items(brands, key = { it.id }) { brand ->
              val selected = filterState.selectedBrand.equals(brand.id, ignoreCase = true)
              BrandCircleChip(
                brand = brand,
                label = if (brand.id == "ALL") strings.allBrands else brand.displayName,
                selected = selected,
                onClick = { onBrandClick(brand.id) }
              )
            }
          }
        }
      }

      // 4. Filter / Sort / City Control Bar
      item(key = "filter_bar") {
        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
          FilterSortCityBar(
            strings = strings,
            filterState = filterState,
            cities = cities,
            onOpenFilterSheet = onOpenFilterSheet,
            onSelectSort = onSelectSort,
            onSelectCity = onSelectCity
          )
        }
      }

      // 5. Listings Count Header
      item(key = "listing_count_row") {
        Row(
          modifier =
            Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "${listings.size} ${strings.carsAvailableSuffix}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          if (filterState.hasAnyActiveFilter || activeCategory != TopCategory.ALL_CARS) {
            TextButton(
              onClick = onResetFilters,
              modifier = Modifier.testTag("reset_filters_button")
            ) {
              Text(
                text = strings.resetFilters,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }
      }

      // 6. Car Listings Feed or Empty State
      if (listings.isEmpty()) {
        item(key = "empty_listings") {
          Box(
            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)
          ) {
            EmptySearchResultsCard(strings = strings, onResetFilters = onResetFilters)
          }
        }
      } else {
        items(
          items = chunkedListings,
          key = { row -> row.joinToString("_") { it.id } }
        ) { rowCars ->
          Row(
            modifier =
              Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            rowCars.forEach { car ->
              CarListingCard(
                car = car,
                strings = strings,
                isFavorite = favoriteIds.contains(car.id),
                showDeleteAction = false,
                onClick = { onCarClick(car) },
                onToggleFavorite = { onToggleFavorite(car.id) },
                modifier = Modifier.weight(1f)
              )
            }
            if (isTwoColumn && rowCars.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SellYourCarBanner(
  strings: AppStrings,
  onStartSellingClick: () -> Unit
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 6.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(
          modifier = Modifier.weight(1.35f).padding(start = 18.dp, top = 18.dp, bottom = 18.dp, end = 8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = strings.bannerTitle,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White
          )
          Text(
            text = strings.bannerSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.88f)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Button(
            onClick = onStartSellingClick,
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = extra.heroStart
              ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.height(48.dp).testTag("start_selling_button")
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.bannerButton,
              style = MaterialTheme.typography.labelLarge
            )
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .height(164.dp)
              .padding(top = 14.dp)
              .clip(RoundedCornerShape(topStart = 20.dp))
        ) {
          SubcomposeAsyncImage(
            model =
              "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=700&q=85",
            contentDescription = "Featured Sedan",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = {
              Box(
                modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Filled.DirectionsCar,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(48.dp)
                )
              }
            }
          )
        }
      }
    }
  }
}

@Composable
private fun ShowroomCard(showroom: Showroom, onClick: () -> Unit) {
  val extra = AutoBazarThemeTokens.colors
  val accent = Color(showroom.accentHex)
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.cardBorder),
    shadowElevation = 1.dp,
    modifier = Modifier.width(126.dp).testTag("showroom_${showroom.searchMake}")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = showroom.monogram,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
          color = accent
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = showroom.name,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = showroom.subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun BrandCircleChip(
  brand: BrandFilter,
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  val extra = AutoBazarThemeTokens.colors
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Surface(
      onClick = onClick,
      shape = CircleShape,
      color =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
      border =
        BorderStroke(
          width = if (selected) 2.dp else 1.5.dp,
          color = if (selected) MaterialTheme.colorScheme.primary else extra.cardBorder
        ),
      shadowElevation = if (selected) 4.dp else 0.dp,
      modifier = Modifier.size(56.dp).testTag("brand_chip_${brand.id}")
    ) {
      Box(contentAlignment = Alignment.Center) {
        if (brand.id == "ALL") {
          Icon(
            imageVector = Icons.Filled.ListAlt,
            contentDescription = label,
            tint =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
          )
        } else {
          Text(
            text = brand.badgeCode,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color =
              if (selected) MaterialTheme.colorScheme.onPrimary
              else MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
      color =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1
    )
  }
}

@Composable
private fun FilterSortCityBar(
  strings: AppStrings,
  filterState: FilterState,
  cities: List<String>,
  onOpenFilterSheet: () -> Unit,
  onSelectSort: (SortOption) -> Unit,
  onSelectCity: (String) -> Unit
) {
  val extra = AutoBazarThemeTokens.colors
  var sortExpanded by remember { mutableStateOf(false) }
  var cityExpanded by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.cardBorder),
    shadowElevation = 1.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(48.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Filter Button
      Surface(
        onClick = onOpenFilterSheet,
        color = Color.Transparent,
        modifier = Modifier.weight(1f).height(48.dp).testTag("filter_button")
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Filled.Tune,
            contentDescription = strings.filterLabel,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = strings.filterLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          if (filterState.hasAdvancedFilters) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
              modifier =
                Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
            )
          }
        }
      }

      VerticalDivider(color = extra.cardBorder, modifier = Modifier.height(26.dp))

      // Sort Dropdown
      Box(modifier = Modifier.weight(1.15f)) {
        Surface(
          onClick = { sortExpanded = true },
          color = Color.Transparent,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sort_dropdown_button")
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Text(
              text = strings.localizedSort(filterState.sortOption),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Icon(
              imageVector = Icons.Filled.KeyboardArrowDown,
              contentDescription = strings.sortLabel,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }
        }
        DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
          SortOption.entries.forEach { option ->
            DropdownMenuItem(
              text = { Text(strings.localizedSort(option)) },
              onClick = {
                onSelectSort(option)
                sortExpanded = false
              }
            )
          }
        }
      }

      VerticalDivider(color = extra.cardBorder, modifier = Modifier.height(26.dp))

      // City Dropdown
      Box(modifier = Modifier.weight(1f)) {
        Surface(
          onClick = { cityExpanded = true },
          color = Color.Transparent,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("city_dropdown_button")
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Text(
              text = strings.localizedCity(filterState.selectedCity),
              style = MaterialTheme.typography.labelLarge,
              color =
                if (filterState.selectedCity == "ALL") MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Icon(
              imageVector = Icons.Filled.KeyboardArrowDown,
              contentDescription = strings.cityLabel,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
          }
        }
        DropdownMenu(expanded = cityExpanded, onDismissRequest = { cityExpanded = false }) {
          cities.forEach { city ->
            DropdownMenuItem(
              text = { Text(strings.localizedCity(city)) },
              onClick = {
                onSelectCity(city)
                cityExpanded = false
              }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptySearchResultsCard(
  strings: AppStrings,
  onResetFilters: () -> Unit
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.cardBorder),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier =
          Modifier.size(56.dp).clip(CircleShape).background(extra.subtleSurface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Filled.SearchOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(28.dp)
        )
      }
      Text(
        text = strings.noResultsTitle,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Text(
        text = strings.noResultsSub,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      Button(
        onClick = onResetFilters,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(top = 4.dp).height(48.dp)
      ) {
        Text(text = strings.resetFilters, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
