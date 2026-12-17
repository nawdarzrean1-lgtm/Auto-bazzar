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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.model.CarListing
import com.example.model.CloudSyncStatus
import com.example.model.WalkthroughVideo
import com.example.ui.components.CarListingCard
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

@Composable
fun FavoritesScreen(
  strings: AppStrings,
  favoriteListings: List<CarListing>,
  onCarClick: (CarListing) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoColumn = maxWidth >= 640.dp
    val chunked = remember(favoriteListings, isTwoColumn) {
      if (isTwoColumn) favoriteListings.chunked(2) else favoriteListings.map { listOf(it) }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item(key = "fav_header") {
        Text(
          text = strings.navFavorites,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)
        )
      }

      if (favoriteListings.isEmpty()) {
        item(key = "fav_empty") {
          Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
            EmptyStateCard(
              icon = {
                Icon(
                  imageVector = Icons.Filled.FavoriteBorder,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(30.dp)
                )
              },
              title = strings.noFavTitle,
              subtitle = strings.noFavSub
            )
          }
        }
      } else {
        items(items = chunked, key = { row -> row.joinToString("_") { it.id } }) { rowCars ->
          Row(
            modifier =
              Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            rowCars.forEach { car ->
              CarListingCard(
                car = car,
                strings = strings,
                isFavorite = true,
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
fun VideosScreen(
  strings: AppStrings,
  videos: List<WalkthroughVideo>,
  onVideoClick: (WalkthroughVideo) -> Unit,
  modifier: Modifier = Modifier
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoColumn = maxWidth >= 640.dp
    val chunked = remember(videos, isTwoColumn) {
      if (isTwoColumn) videos.chunked(2) else videos.map { listOf(it) }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item(key = "videos_header") {
        Column(
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = strings.videosTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = strings.videosSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      items(items = chunked, key = { row -> row.joinToString("_") { it.id } }) { rowVideos ->
        Row(
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          rowVideos.forEach { video ->
            VideoWalkthroughCard(
              video = video,
              strings = strings,
              onClick = { onVideoClick(video) },
              modifier = Modifier.weight(1f)
            )
          }
          if (isTwoColumn && rowVideos.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun VideoWalkthroughCard(
  video: WalkthroughVideo,
  strings: AppStrings,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.cardBorder),
    shadowElevation = 2.dp,
    modifier = modifier.fillMaxWidth().testTag("video_card_${video.id}")
  ) {
    Column {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black.copy(alpha = 0.85f))
      ) {
        SubcomposeAsyncImage(
          model = video.thumbnailUrl,
          contentDescription = video.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.92f),
          shadowElevation = 6.dp,
          modifier = Modifier.align(Alignment.Center).size(50.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = strings.watchWalkthrough,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(28.dp)
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.Black.copy(alpha = 0.72f),
          modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
        ) {
          Text(
            text = video.duration,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = video.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "${strings.localizedCity(video.city)} • ${video.viewsLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
fun ProfileScreen(
  strings: AppStrings,
  myListings: List<CarListing>,
  favoriteIds: Set<String>,
  syncStatus: CloudSyncStatus,
  syncMessage: String?,
  onStartSellingClick: () -> Unit,
  onSyncNowClick: () -> Unit,
  onCarClick: (CarListing) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onDeleteListing: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isTwoColumn = maxWidth >= 640.dp
    val chunked = remember(myListings, isTwoColumn) {
      if (isTwoColumn) myListings.chunked(2) else myListings.map { listOf(it) }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Profile Summary Card
      item(key = "profile_card") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, extra.cardBorder),
          shadowElevation = 2.dp,
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Box(
              modifier =
                Modifier.size(56.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "AB",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onPrimary
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.profileSellerTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text =
                  "${strings.profileSubPrefix} • ${myListings.size} ${strings.myUploadsLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Button(
              onClick = onStartSellingClick,
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 14.dp),
              modifier = Modifier.height(48.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = strings.sellShort, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Supabase Cloud Sync Status Card
      item(key = "supabase_sync_card") {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = extra.subtleSurface,
          border = BorderStroke(1.dp, extra.cardBorder),
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            when (syncStatus) {
              CloudSyncStatus.SYNCING ->
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
              CloudSyncStatus.CONNECTED ->
                Icon(
                  imageVector = Icons.Filled.CloudDone,
                  contentDescription = null,
                  tint = extra.whatsappGreen,
                  modifier = Modifier.size(24.dp)
                )
              CloudSyncStatus.LOCAL_ONLY_NEEDS_SECRETS ->
                Icon(
                  imageVector = Icons.Filled.CloudQueue,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp)
                )
              CloudSyncStatus.ERROR ->
                Icon(
                  imageVector = Icons.Filled.CloudOff,
                  contentDescription = null,
                  tint = extra.favoriteHeart,
                  modifier = Modifier.size(24.dp)
                )
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              Text(
                text = strings.cloudSyncTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
              )
              val statusDescription =
                when (syncStatus) {
                  CloudSyncStatus.CONNECTED -> strings.cloudConnected
                  CloudSyncStatus.SYNCING -> strings.cloudSyncing
                  CloudSyncStatus.LOCAL_ONLY_NEEDS_SECRETS -> strings.cloudLocalHint
                  CloudSyncStatus.ERROR -> syncMessage ?: strings.cloudErrorHint
                }
              Text(
                text = statusDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            if (syncStatus != CloudSyncStatus.LOCAL_ONLY_NEEDS_SECRETS &&
              syncStatus != CloudSyncStatus.SYNCING
            ) {
              OutlinedButton(
                onClick = onSyncNowClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
              ) {
                Icon(
                  imageVector = Icons.Filled.Refresh,
                  contentDescription = strings.refreshListings,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          }
        }
      }

      // Section Title
      item(key = "my_listings_title") {
        Text(
          text = strings.myListingsTitle,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)
        )
      }

      if (myListings.isEmpty()) {
        item(key = "my_listings_empty") {
          Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth().padding(horizontal = 16.dp)) {
            EmptyStateCard(
              icon = {
                Icon(
                  imageVector = Icons.Filled.DirectionsCar,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(30.dp)
                )
              },
              title = strings.noUploadsTitle,
              subtitle = strings.noUploadsSub,
              actionLabel = strings.bannerButton,
              onAction = onStartSellingClick
            )
          }
        }
      } else {
        items(items = chunked, key = { row -> row.joinToString("_") { it.id } }) { rowCars ->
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
                showDeleteAction = true,
                onClick = { onCarClick(car) },
                onToggleFavorite = { onToggleFavorite(car.id) },
                onDelete = { onDeleteListing(car.id) },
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
private fun EmptyStateCard(
  icon: @Composable () -> Unit,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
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
        modifier = Modifier.size(56.dp).clip(CircleShape).background(extra.subtleSurface),
        contentAlignment = Alignment.Center
      ) {
        icon()
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      if (actionLabel != null && onAction != null) {
        Button(
          onClick = onAction,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.padding(top = 4.dp).height(48.dp)
        ) {
          Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
