package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FilterState
import com.example.model.FuelType
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
  strings: AppStrings,
  currentFilter: FilterState,
  onDismiss: () -> Unit,
  onReset: () -> Unit,
  onApply: (minYear: Int?, maxYear: Int?, maxPriceUsd: Int?, maxMileageKm: Int?, fuelType: FuelType) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var maxPriceText by remember(currentFilter) {
    mutableStateOf(currentFilter.maxPriceUsd?.toString().orEmpty())
  }
  var minYearText by remember(currentFilter) {
    mutableStateOf(currentFilter.minYear?.toString().orEmpty())
  }
  var maxYearText by remember(currentFilter) {
    mutableStateOf(currentFilter.maxYear?.toString().orEmpty())
  }
  var maxMileageText by remember(currentFilter) {
    mutableStateOf(currentFilter.maxMileageKm?.toString().orEmpty())
  }
  var selectedFuel by remember(currentFilter) { mutableStateOf(currentFilter.fuelType) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = strings.filterSheetTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
        }
      }

      HorizontalDivider()

      // Fuel Type Chips
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.fuelTypeLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FuelType.entries.forEach { fuel ->
            FilterChip(
              selected = selectedFuel == fuel,
              onClick = { selectedFuel = fuel },
              label = { Text(strings.localizedFuel(fuel)) },
              modifier = Modifier.height(48.dp)
            )
          }
        }
      }

      // Year Range
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(
          value = minYearText,
          onValueChange = { minYearText = it.filter(Char::isDigit).take(4) },
          label = { Text(strings.minYearLabel) },
          placeholder = { Text("2018") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
          value = maxYearText,
          onValueChange = { maxYearText = it.filter(Char::isDigit).take(4) },
          label = { Text(strings.maxYearLabel) },
          placeholder = { Text("2026") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f)
        )
      }

      // Max Price
      OutlinedTextField(
        value = maxPriceText,
        onValueChange = { maxPriceText = it.filter(Char::isDigit) },
        label = { Text(strings.maxPriceLabel) },
        placeholder = { Text("50000") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      )

      // Max Mileage
      OutlinedTextField(
        value = maxMileageText,
        onValueChange = { maxMileageText = it.filter(Char::isDigit) },
        label = { Text(strings.maxMileageLabel) },
        placeholder = { Text("100000") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = {
            onReset()
            onDismiss()
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp)
        ) {
          Text(strings.resetFilters)
        }
        Button(
          onClick = {
            onApply(
              minYearText.toIntOrNull(),
              maxYearText.toIntOrNull(),
              maxPriceText.toIntOrNull(),
              maxMileageText.toIntOrNull(),
              selectedFuel
            )
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("apply_filters_button")
        ) {
          Text(strings.applyBtn)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
  strings: AppStrings,
  listingCount: Int,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState()
  val extra = AutoBazarThemeTokens.colors

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = strings.notificationsTitle,
          style = MaterialTheme.typography.titleLarge
        )
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = extra.subtleSurface,
        border = BorderStroke(1.dp, extra.cardBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Filled.NotificationsNone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp)
          )
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "$listingCount ${strings.carsAvailableSuffix}",
              style = MaterialTheme.typography.titleSmall
            )
            Text(
              text = strings.notificationsEmpty,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
    }
  }
}
