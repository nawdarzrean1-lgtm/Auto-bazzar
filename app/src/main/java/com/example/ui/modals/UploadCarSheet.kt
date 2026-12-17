package com.example.ui.modals

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.model.CarBodyType
import com.example.model.FuelType
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AutoBazarThemeTokens

private val MakesList =
  listOf(
    "Toyota",
    "BMW",
    "Mercedes",
    "Ford",
    "Nissan",
    "Kia",
    "Hyundai",
    "Lexus",
    "Audi",
    "Land Rover",
    "Dodge",
    "Chevrolet",
    "Volkswagen",
    "Geely"
  )

private val UploadCitiesList = listOf("Erbil", "Sulaymaniyah", "Duhok", "Kirkuk", "Baghdad")

private val SamplePresetPhotos =
  listOf(
    "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=900&q=85",
    "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=900&q=85",
    "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=900&q=85",
    "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=900&q=85"
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadCarSheet(
  strings: AppStrings,
  isPublishing: Boolean,
  onDismiss: () -> Unit,
  onPublish: (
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
  ) -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val extra = AutoBazarThemeTokens.colors

  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var presetUrl by remember { mutableStateOf<String?>(null) }
  var make by remember { mutableStateOf("Toyota") }
  var model by remember { mutableStateOf("") }
  var yearText by remember { mutableStateOf("2024") }
  var priceText by remember { mutableStateOf("") }
  var mileageText by remember { mutableStateOf("") }
  var fuelType by remember { mutableStateOf(FuelType.PETROL) }
  var bodyType by remember { mutableStateOf(CarBodyType.SEDAN) }
  var city by remember { mutableStateOf("Erbil") }
  var phone by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  var makeExpanded by remember { mutableStateOf(false) }
  var cityExpanded by remember { mutableStateOf(false) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
      onResult = { uri ->
        if (uri != null) {
          pickedUri = uri
          presetUrl = null
        }
      }
    )

  ModalBottomSheet(
    onDismissRequest = { if (!isPublishing) onDismiss() },
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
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
        Column {
          Text(
            text = strings.uploadModalTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = strings.uploadModalSub,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        IconButton(onClick = { if (!isPublishing) onDismiss() }) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
        }
      }

      HorizontalDivider()

      // Photo Picker Area
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = strings.uploadPhotoLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface
        )

        val previewModel: Any? = pickedUri ?: presetUrl
        Surface(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(18.dp),
          color = extra.subtleSurface,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth().height(168.dp).testTag("pick_car_photo_button")
        ) {
          if (previewModel != null) {
            Box(modifier = Modifier.fillMaxSize()) {
              SubcomposeAsyncImage(
                model = previewModel,
                contentDescription = strings.uploadPhotoLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                  )
                  Text(
                    text = strings.uploadPhotoTap,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            }
          } else {
            Column(
              modifier = Modifier.fillMaxSize().padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Box(
                modifier =
                  Modifier.size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Filled.AddAPhoto,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = strings.uploadPhotoTap,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = strings.uploadPhotoHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        // Quick sample photo thumbnails
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = strings.orPickPreset,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          SamplePresetPhotos.forEachIndexed { idx, url ->
            val selected = presetUrl == url && pickedUri == null
            Surface(
              onClick = {
                pickedUri = null
                presetUrl = url
              },
              shape = RoundedCornerShape(10.dp),
              border =
                BorderStroke(
                  width = if (selected) 2.dp else 1.dp,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary else extra.cardBorder
                ),
              modifier = Modifier.size(width = 64.dp, height = 48.dp).testTag("preset_photo_$idx")
            ) {
              Box(modifier = Modifier.fillMaxSize()) {
                SubcomposeAsyncImage(
                  model = url,
                  contentDescription = "Sample car $idx",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
                if (selected) {
                  Box(
                    modifier =
                      Modifier.align(Alignment.Center)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimary,
                      modifier = Modifier.size(14.dp)
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Make & Model Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(modifier = Modifier.weight(1f)) {
          Surface(
            onClick = { makeExpanded = true },
            shape = RoundedCornerShape(14.dp),
            color = extra.subtleSurface,
            border = BorderStroke(1.dp, extra.cardBorder),
            modifier = Modifier.fillMaxWidth().height(56.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text(
                  text = strings.fieldMake,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = make,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = strings.fieldMake
              )
            }
          }
          DropdownMenu(expanded = makeExpanded, onDismissRequest = { makeExpanded = false }) {
            MakesList.forEach { option ->
              DropdownMenuItem(
                text = { Text(option) },
                onClick = {
                  make = option
                  makeExpanded = false
                }
              )
            }
          }
        }

        OutlinedTextField(
          value = model,
          onValueChange = {
            model = it
            validationError = null
          },
          label = { Text(strings.fieldModel) },
          placeholder = { Text(strings.fieldModelHint) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.2f).testTag("upload_model_input")
        )
      }

      // Year, Price, Mileage
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = yearText,
          onValueChange = {
            yearText = it.filter(Char::isDigit).take(4)
            validationError = null
          },
          label = { Text(strings.fieldYear) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(0.85f).testTag("upload_year_input")
        )
        OutlinedTextField(
          value = priceText,
          onValueChange = {
            priceText = it.filter(Char::isDigit)
            validationError = null
          },
          label = { Text(strings.fieldPrice) },
          placeholder = { Text("24500") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("upload_price_input")
        )
        OutlinedTextField(
          value = mileageText,
          onValueChange = {
            mileageText = it.filter(Char::isDigit)
            validationError = null
          },
          label = { Text(strings.fieldMileage) },
          placeholder = { Text("18000") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.1f).testTag("upload_mileage_input")
        )
      }

      // Fuel Type Chips
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.fieldFuel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FuelType.entries
            .filter { it != FuelType.ALL }
            .forEach { fuel ->
              FilterChip(
                selected = fuelType == fuel,
                onClick = { fuelType = fuel },
                label = { Text(strings.localizedFuel(fuel)) },
                modifier = Modifier.height(48.dp)
              )
            }
        }
      }

      // Body Type Chips
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = strings.fieldBodyType,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CarBodyType.entries.forEach { body ->
            FilterChip(
              selected = bodyType == body,
              onClick = { bodyType = body },
              label = { Text(strings.localizedBodyType(body)) },
              modifier = Modifier.height(48.dp)
            )
          }
        }
      }

      // City & Phone
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(modifier = Modifier.weight(0.95f)) {
          Surface(
            onClick = { cityExpanded = true },
            shape = RoundedCornerShape(14.dp),
            color = extra.subtleSurface,
            border = BorderStroke(1.dp, extra.cardBorder),
            modifier = Modifier.fillMaxWidth().height(56.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text(
                  text = strings.fieldCity,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = strings.localizedCity(city),
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = strings.fieldCity
              )
            }
          }
          DropdownMenu(expanded = cityExpanded, onDismissRequest = { cityExpanded = false }) {
            UploadCitiesList.forEach { option ->
              DropdownMenuItem(
                text = { Text(strings.localizedCity(option)) },
                onClick = {
                  city = option
                  cityExpanded = false
                }
              )
            }
          }
        }

        OutlinedTextField(
          value = phone,
          onValueChange = {
            phone = it
            validationError = null
          },
          label = { Text(strings.fieldPhone) },
          placeholder = { Text("0750 123 4567") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.15f).testTag("upload_phone_input")
        )
      }

      // Description
      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text(strings.fieldDesc) },
        placeholder = { Text(strings.fieldDescHint) },
        minLines = 3,
        maxLines = 4,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("upload_desc_input")
      )

      if (validationError != null) {
        Text(
          text = validationError.orEmpty(),
          style = MaterialTheme.typography.bodySmall,
          color = extra.favoriteHeart
        )
      }

      Button(
        enabled = !isPublishing,
        onClick = {
          val parsedYear = yearText.toIntOrNull()
          val parsedPrice = priceText.toIntOrNull()
          val parsedMileage = mileageText.toIntOrNull()
          if (
            model.isBlank() ||
              parsedYear == null ||
              parsedPrice == null ||
              parsedMileage == null ||
              phone.isBlank()
          ) {
            validationError = strings.validationMissingFields
            return@Button
          }
          onPublish(
            make,
            model,
            parsedYear,
            parsedPrice,
            parsedMileage,
            city,
            fuelType.id,
            bodyType.id,
            phone,
            description,
            pickedUri,
            presetUrl
          )
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("publish_car_button")
      ) {
        if (isPublishing) {
          CircularProgressIndicator(
            color = MaterialTheme.colorScheme.onPrimary,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(text = strings.publishingBtn, style = MaterialTheme.typography.labelLarge)
        } else {
          Text(text = strings.publishBtn, style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
