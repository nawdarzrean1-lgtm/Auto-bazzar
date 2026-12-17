package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "autobazar_prefs")

class UserPreferencesDataStore(private val context: Context) {
  private val keyLanguage = stringPreferencesKey("app_language")
  private val keyDeviceOwnerId = stringPreferencesKey("device_owner_id")

  val languageFlow: Flow<AppLanguage> =
    context.dataStore.data.map { prefs ->
      when (prefs[keyLanguage]) {
        AppLanguage.KU.code -> AppLanguage.KU
        else -> AppLanguage.EN
      }
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs -> prefs[keyLanguage] = language.code }
  }

  suspend fun getOrCreateDeviceOwnerId(): String {
    val existing = context.dataStore.data.first()[keyDeviceOwnerId]
    if (!existing.isNullOrBlank()) return existing
    val generated = "seller_${UUID.randomUUID().toString().take(12)}"
    context.dataStore.edit { prefs -> prefs[keyDeviceOwnerId] = generated }
    return generated
  }
}
