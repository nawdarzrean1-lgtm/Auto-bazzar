package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.model.CarListing
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CarListingCard(
  car: CarListing,
  strings: AppStrings,
  isFavorite: Boolean,
  showDeleteAction: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.cardBorder),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("car_card_${car.id}")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Car Photo Thumbnail
      Box(
        modifier =
          Modifier.width(128.dp)
            .height(102.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(extra.subtleSurface)
      ) {
        SubcomposeAsyncImage(
          model = car.imageUrl,
          contentDescription = "${car.year} ${car.make} ${car.model}",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
          loading = {
            Box(
              modifier = Modifier.fillMaxSize().background(extra.subtleSurface),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(30.dp)
              )
            }
          },
          error = {
            Box(
              modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
              )
            }
          }
        )

        if (car.sponsored) {
          Box(
            modifier =
              Modifier.align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                  Brush.horizontalGradient(listOf(extra.sponsoredStart, extra.sponsoredEnd))
                )
                .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = strings.sponsoredBadge,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
          }
        }

        if (car.isUserUpload) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = strings.yourListingBadge,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onPrimary
            )
          }
        }
      }

      // Details Column
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "${car.make} ${car.model}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("favorite_btn_${car.id}")
          ) {
            Icon(
              imageVector =
                if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = strings.navFavorites,
              tint =
                if (isFavorite) extra.favoriteHeart
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp)
            )
          }
        }

        Text(
          text =
            "${car.year} • ${formatMileage(car.mileageKm, strings.kmUnit)} • ${strings.localizedFuel(car.fuelType)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Text(
          text = strings.localizedCity(car.city),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = formatUsd(car.priceUsd),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.primary
          )

          if (showDeleteAction && car.isUserUpload && onDelete != null) {
            TextButton(
              onClick = onDelete,
              modifier = Modifier.testTag("delete_listing_btn_${car.id}")
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = strings.deleteListing,
                tint = extra.favoriteHeart,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = strings.deleteListing,
                style = MaterialTheme.typography.labelMedium,
                color = extra.favoriteHeart,
                modifier = Modifier.padding(start = 4.dp)
              )
            }
          }
        }
      }
    }
  }
}

fun formatUsd(amount: Int): String =
  "$" + NumberFormat.getNumberInstance(Locale.US).format(amount)

fun formatMileage(km: Int, unit: String): String =
  NumberFormat.getNumberInstance(Locale.US).format(km) + " " + unit
