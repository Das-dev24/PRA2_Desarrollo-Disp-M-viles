package edu.uoc.uocludoteca.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    val lastEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_LAST_EMAIL] ?: ""
    }

    suspend fun saveLastEmail(email: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LAST_EMAIL] = email
        }
    }

    companion object {
        private val KEY_LAST_EMAIL = stringPreferencesKey("last_email")
    }
}
