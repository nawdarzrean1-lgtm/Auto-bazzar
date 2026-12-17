package com.example.ui.modals

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.model.CarListing
import com.example.ui.components.formatMileage
import com.example.ui.components.formatUsd
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarDetailSheet(
  car: CarListing,
  strings: AppStrings,
  isFavorite: Boolean,
  onDismiss: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDeleteListing: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val context = LocalContext.current
  val extra = AutoBazarThemeTokens.colors
  val cleanPhone = car.phone.replace("\\s+".toRegex(), "")

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    dragHandle = null,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
    ) {
      // Hero Photo Header
      Box(
        modifier = Modifier.fillMaxWidth().height(250.dp).background(extra.subtleSurface)
      ) {
        SubcomposeAsyncImage(
          model = car.imageUrl,
          contentDescription = "${car.year} ${car.make} ${car.model}",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
          error = {
            Box(
              modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
              )
            }
          }
        )

        if (car.sponsored) {
          Box(
            modifier =
              Modifier.align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                  Brush.horizontalGradient(listOf(extra.sponsoredStart, extra.sponsoredEnd))
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
          ) {
            Text(
              text = strings.sponsoredBadge,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
          }
        }

        Row(
          modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shadowElevation = 4.dp
          ) {
            IconButton(onClick = onToggleFavorite) {
              Icon(
                imageVector =
                  if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = strings.navFavorites,
                tint =
                  if (isFavorite) extra.favoriteHeart else MaterialTheme.colorScheme.onSurface
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shadowElevation = 4.dp
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_detail_button")
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
      ) {
        // Title & USD Price
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
              text = "${car.year} ${car.make} ${car.model}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = strings.localizedCity(car.city),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Text(
            text = formatUsd(car.priceUsd),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
          )
        }

        // 4 Spec Tiles
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SpecTile(
            label = strings.fieldYear,
            value = car.year.toString(),
            modifier = Modifier.weight(1f)
          )
          SpecTile(
            label = strings.fieldMileage,
            value = formatMileage(car.mileageKm, strings.kmUnit),
            modifier = Modifier.weight(1f)
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SpecTile(
            label = strings.fieldFuel,
            value = strings.localizedFuel(car.fuelType),
            modifier = Modifier.weight(1f)
          )
          SpecTile(
            label = strings.fieldBodyType,
            value = strings.localizedBodyType(car.bodyType),
            modifier = Modifier.weight(1f)
          )
        }

        // Description
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.fieldDesc.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = car.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        // Call & WhatsApp Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = {
              val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
              runCatching { context.startActivity(intent) }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("call_seller_button")
          ) {
            Icon(
              imageVector = Icons.Filled.Phone,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = strings.callSeller, style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = {
              val digits = cleanPhone.removePrefix("0")
              val waUri = Uri.parse("https://wa.me/964$digits")
              val intent = Intent(Intent.ACTION_VIEW, waUri)
              runCatching { context.startActivity(intent) }
            },
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = extra.whatsappGreen,
                contentColor = Color.White
              ),
            modifier = Modifier.weight(1f).height(50.dp).testTag("whatsapp_seller_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Chat,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = strings.whatsapp, style = MaterialTheme.typography.labelLarge)
          }
        }

        if (car.isUserUpload) {
          OutlinedButton(
            onClick = onDeleteListing,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, extra.favoriteHeart),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("detail_delete_button")
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = null,
              tint = extra.favoriteHeart,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.deleteListing,
              style = MaterialTheme.typography.labelLarge,
              color = extra.favoriteHeart
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SpecTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  val extra = AutoBazarThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = extra.subtleSurface,
    border = BorderStroke(1.dp, extra.cardBorder),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
