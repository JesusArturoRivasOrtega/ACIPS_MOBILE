package com.example.acips.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "acips_user_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val KEY_USER_UID   = stringPreferencesKey("user_uid")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_USER_NAME  = stringPreferencesKey("user_name")
        val KEY_USER_ROL   = stringPreferencesKey("user_rol")
    }

    val hasSeenOnboarding: Flow<Boolean> = context.dataStore.data.map { it[KEY_HAS_SEEN_ONBOARDING] ?: false }
    val userUid:   Flow<String?> = context.dataStore.data.map { it[KEY_USER_UID]?.takeIf(String::isNotBlank) }
    val userName:  Flow<String?> = context.dataStore.data.map { it[KEY_USER_NAME]?.takeIf(String::isNotBlank) }
    val userEmail: Flow<String?> = context.dataStore.data.map { it[KEY_USER_EMAIL]?.takeIf(String::isNotBlank) }
    val userRol:   Flow<String?> = context.dataStore.data.map { it[KEY_USER_ROL]?.takeIf(String::isNotBlank) }

    suspend fun setOnboardingSeen() {
        context.dataStore.edit { it[KEY_HAS_SEEN_ONBOARDING] = true }
    }

    suspend fun saveUserSession(uid: String, email: String?, name: String?, rol: String?) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_UID] = uid
            if (!email.isNullOrBlank()) prefs[KEY_USER_EMAIL] = email
            if (!name.isNullOrBlank())  prefs[KEY_USER_NAME]  = name
            if (!rol.isNullOrBlank())   prefs[KEY_USER_ROL]   = rol
        }
    }

    suspend fun clearUserSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER_UID)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_ROL)
        }
    }
}
