package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "anjofit_prefs")

class SessionPreferences(private val context: Context) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val PREFERRED_CITY = stringPreferencesKey("preferred_city")
        val ACTIVE_ROLE = stringPreferencesKey("active_role")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val sessionFlow: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        val userId = prefs[Keys.USER_ID]
        if (!token.isNullOrBlank() && !userId.isNullOrBlank()) {
            UserSession(
                accessToken = token,
                refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty(),
                userId = userId,
                email = prefs[Keys.USER_EMAIL].orEmpty()
            )
        } else null
    }

    val darkThemeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: false
    }

    val cityFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PREFERRED_CITY] ?: "São Paulo, SP"
    }

    val activeRoleFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_ROLE] ?: "solicitante"
    }

    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    suspend fun saveSession(session: UserSession) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.USER_EMAIL] = session.email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_EMAIL)
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setPreferredCity(city: String) {
        context.dataStore.edit { it[Keys.PREFERRED_CITY] = city }
    }

    suspend fun setActiveRole(role: String) {
        context.dataStore.edit { it[Keys.ACTIVE_ROLE] = role }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }
}
