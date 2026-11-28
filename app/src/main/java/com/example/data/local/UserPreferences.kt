package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pulselive_prefs")

class UserPreferences(private val context: Context) {
  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val ACTIVE_UID = stringPreferencesKey("active_uid")
    val COMMISSION_PERCENT = intPreferencesKey("commission_percent")
    val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
  }

  val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_THEME] ?: true }
  val activeUid: Flow<String> = context.dataStore.data.map { it[Keys.ACTIVE_UID] ?: "user_me" }
  val commissionPercent: Flow<Int> = context.dataStore.data.map { it[Keys.COMMISSION_PERCENT] ?: 20 }
  val isAdminUnlocked: Flow<Boolean> = context.dataStore.data.map { it[Keys.ADMIN_UNLOCKED] ?: false }

  suspend fun setDarkTheme(dark: Boolean) {
    context.dataStore.edit { it[Keys.DARK_THEME] = dark }
  }

  suspend fun setActiveUid(uid: String) {
    context.dataStore.edit { it[Keys.ACTIVE_UID] = uid }
  }

  suspend fun setCommissionPercent(percent: Int) {
    context.dataStore.edit { it[Keys.COMMISSION_PERCENT] = percent.coerceIn(5, 50) }
  }

  suspend fun setAdminUnlocked(unlocked: Boolean) {
    context.dataStore.edit { it[Keys.ADMIN_UNLOCKED] = unlocked }
  }
}
