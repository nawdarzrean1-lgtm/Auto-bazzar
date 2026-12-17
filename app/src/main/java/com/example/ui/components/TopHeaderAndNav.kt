package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MainTab
import com.example.model.TopCategory
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

@Composable
fun AutoBazarTopHeader(
  strings: AppStrings,
  activeCategory: TopCategory,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  onToggleLanguage: () -> Unit,
  onSelectCategory: (TopCategory) -> Unit,
  onNotificationsClick: () -> Unit,
  onRefreshClick: () -> Unit,
  showSearchBar: Boolean
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Top Row: AutoBazar Brand + Language Switcher
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.DirectionsCar,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(20.dp)
            )
          }
          Text(
            text =
              buildAnnotatedString {
                withStyle(
                  SpanStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                  )
                ) {
                  append(strings.brandPrefix)
                }
                withStyle(
                  SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                  )
                ) {
                  append(strings.brandSuffix)
                }
              },
            style = MaterialTheme.typography.titleLarge
          )
        }

        Surface(
          onClick = onToggleLanguage,
          shape = CircleShape,
          color = extra.subtleSurface,
          border = BorderStroke(1.dp, extra.cardBorder),
          modifier = Modifier.testTag("lang_toggle_button")
        ) {
          Row(
            modifier = Modifier.height(48.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.Language,
              contentDescription = "Switch Language",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = strings.langToggleLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }

      // Category Pill Tabs: All Cars, SUV & 4x4, Sedan, Luxury & Sport
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        CategoryPillTab(
          label = strings.catAllCars,
          selected = activeCategory == TopCategory.ALL_CARS,
          textColor = MaterialTheme.colorScheme.onSurface,
          onClick = { onSelectCategory(TopCategory.ALL_CARS) },
          modifier = Modifier.testTag("category_all_cars_pill")
        )
        CategoryPillTab(
          label = strings.catSuv,
          selected = activeCategory == TopCategory.SUV,
          textColor = MaterialTheme.colorScheme.primary,
          onClick = { onSelectCategory(TopCategory.SUV) },
          modifier = Modifier.testTag("category_suv_pill")
        )
        CategoryPillTab(
          label = strings.catSedan,
          selected = activeCategory == TopCategory.SEDAN,
          textColor = extra.whatsappGreen,
          onClick = { onSelectCategory(TopCategory.SEDAN) },
          modifier = Modifier.testTag("category_sedan_pill")
        )
        CategoryPillTab(
          label = strings.catLuxury,
          selected = activeCategory == TopCategory.LUXURY,
          textColor = extra.realEstateAccent,
          onClick = { onSelectCategory(TopCategory.LUXURY) },
          modifier = Modifier.testTag("category_luxury_pill")
        )
      }

      // Search Bar + Notification Bell + Sync Action
      if (showSearchBar) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = extra.subtleSurface,
            border = BorderStroke(1.dp, extra.cardBorder)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
              Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (searchQuery.isEmpty()) {
                  Text(
                    text = strings.searchPlaceholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                BasicTextField(
                  value = searchQuery,
                  onValueChange = onSearchQueryChange,
                  singleLine = true,
                  textStyle =
                    MaterialTheme.typography.bodyMedium.copy(
                      color = MaterialTheme.colorScheme.onSurface
                    ),
                  cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                  modifier = Modifier.fillMaxWidth().testTag("search_input")
                )
              }
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }

          Surface(
            onClick = onNotificationsClick,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.cardBorder),
            modifier = Modifier.testTag("notification_bell_button")
          ) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
              BadgedBox(
                badge = {
                  Badge(
                    containerColor = extra.favoriteHeart,
                    modifier = Modifier.size(8.dp)
                  )
                }
              ) {
                Icon(
                  imageVector = Icons.Filled.Notifications,
                  contentDescription = strings.notificationsTitle,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }

          Surface(
            onClick = onRefreshClick,
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extra.cardBorder),
            modifier = Modifier.testTag("sync_refresh_button")
          ) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = strings.refreshListings,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryPillTab(
  label: String,
  selected: Boolean,
  textColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else extra.subtleSurface,
    shadowElevation = if (selected) 3.dp else 0.dp,
    modifier = modifier
  ) {
    Box(
      modifier = Modifier.height(48.dp).padding(horizontal = 16.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun AutoBazarBottomNavBar(
  strings: AppStrings,
  activeTab: MainTab,
  favoritesCount: Int,
  onSelectTab: (MainTab) -> Unit,
  onOpenUpload: () -> Unit
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 10.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(color = extra.cardBorder, thickness = 1.dp)
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
      ) {
        Row(
          modifier =
            Modifier.widthIn(max = 840.dp)
              .fillMaxWidth()
              .height(68.dp)
              .padding(horizontal = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceAround
        ) {
          BottomNavItem(
            label = strings.navBrowse,
            icon =
              if (activeTab == MainTab.BROWSE) Icons.Filled.DirectionsCar
              else Icons.Outlined.DirectionsCar,
            selected = activeTab == MainTab.BROWSE,
            onClick = { onSelectTab(MainTab.BROWSE) },
            modifier = Modifier.weight(1f).testTag("nav_browse")
          )

          BottomNavItem(
            label = strings.navVideos,
            icon =
              if (activeTab == MainTab.VIDEOS) Icons.Filled.PlayCircle
              else Icons.Outlined.PlayCircle,
            selected = activeTab == MainTab.VIDEOS,
            onClick = { onSelectTab(MainTab.VIDEOS) },
            modifier = Modifier.weight(1f).testTag("nav_videos")
          )

          // Center Floating Blue "+" Upload Button
          Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
          ) {
            Surface(
              onClick = onOpenUpload,
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.primary,
              shadowElevation = 8.dp,
              border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface),
              modifier = Modifier.offset(y = (-10).dp).testTag("upload_fab_button")
            ) {
              Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = strings.uploadModalTitle,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(28.dp)
                )
              }
            }
          }

          BottomNavItem(
            label = strings.navFavorites,
            icon =
              if (activeTab == MainTab.FAVORITES) Icons.Filled.Favorite
              else Icons.Outlined.FavoriteBorder,
            selected = activeTab == MainTab.FAVORITES,
            badgeCount = favoritesCount,
            onClick = { onSelectTab(MainTab.FAVORITES) },
            modifier = Modifier.weight(1f).testTag("nav_favorites")
          )

          BottomNavItem(
            label = strings.navProfile,
            icon =
              if (activeTab == MainTab.PROFILE) Icons.Filled.Person
              else Icons.Outlined.Person,
            selected = activeTab == MainTab.PROFILE,
            onClick = { onSelectTab(MainTab.PROFILE) },
            modifier = Modifier.weight(1f).testTag("nav_profile")
          )
        }
      }
    }
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  badgeCount: Int = 0,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  val tint =
    if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    onClick = onClick,
    color = Color.Transparent,
    shape = RoundedCornerShape(12.dp),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.height(56.dp).padding(horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      if (badgeCount > 0) {
        BadgedBox(
          badge = {
            Badge(containerColor = extra.favoriteHeart, contentColor = Color.White) {
              Text(
                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        ) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
          )
        }
      } else {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
          modifier = Modifier.size(22.dp)
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
        color = tint,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
