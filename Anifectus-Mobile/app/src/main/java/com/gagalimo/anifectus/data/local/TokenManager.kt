package com.gagalimo.anifectus.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gagalimo.anifectus.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "anifectus_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_PHONE = stringPreferencesKey("user_phone")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_VERIFICATION = stringPreferencesKey("user_verification_status")
        private val KEY_BASE_URL = stringPreferencesKey("api_base_url")

        const val DEFAULT_BASE_URL = "http://10.0.2.2:8000/api/v1/"
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_TOKEN]
    }

    val userFlow: Flow<UserDto?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_USER_ID] ?: return@map null
        UserDto(
            id = id,
            name = prefs[KEY_USER_NAME] ?: "",
            email = prefs[KEY_USER_EMAIL] ?: "",
            phone = prefs[KEY_USER_PHONE],
            role = prefs[KEY_USER_ROLE] ?: "adopter",
            verificationStatus = prefs[KEY_USER_VERIFICATION] ?: "pending"
        )
    }

    val baseUrlFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BASE_URL] ?: DEFAULT_BASE_URL
    }

    suspend fun saveAuth(token: String, user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            user.phone?.let { prefs[KEY_USER_PHONE] = it }
            prefs[KEY_USER_ROLE] = user.role
            prefs[KEY_USER_VERIFICATION] = user.verificationStatus
        }
    }

    suspend fun updateUserData(user: UserDto) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            user.phone?.let { prefs[KEY_USER_PHONE] = it }
            prefs[KEY_USER_ROLE] = user.role
            prefs[KEY_USER_VERIFICATION] = user.verificationStatus
        }
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.map { it[KEY_TOKEN] }.first()
    }

    suspend fun getBaseUrl(): String {
        return context.dataStore.data.map { it[KEY_BASE_URL] ?: DEFAULT_BASE_URL }.first()
    }

    suspend fun setBaseUrl(url: String) {
        val trimmed = url.trim().trimEnd('/')
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }
        val base = if (withScheme.endsWith("/api/v1")) withScheme else "$withScheme/api/v1"
        context.dataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = "$base/"
        }
    }

    suspend fun clearAuth() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_PHONE)
            prefs.remove(KEY_USER_ROLE)
            prefs.remove(KEY_USER_VERIFICATION)
        }
    }
}
