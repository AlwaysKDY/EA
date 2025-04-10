package com.example.ea.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("app_prefs")

object AppKeys {
    val LOGGED_IN = booleanPreferencesKey("logged_in")
    val LAST_USERNAME = stringPreferencesKey("last_username")
    val LAST_DEVICE = stringPreferencesKey("last_device")
}

class AppPreferences(private val context: Context) {
    private val store = context.dataStore

    suspend fun setLogin(username: String) {
        store.edit {
            it[AppKeys.LOGGED_IN] = true
            it[AppKeys.LAST_USERNAME] = username
        }
    }

    suspend fun clearLogin() {
        store.edit {
            it[AppKeys.LOGGED_IN] = false
            it.remove(AppKeys.LAST_USERNAME)
        }
    }

    val isLoggedIn: Flow<Boolean> = store.data.map { it[AppKeys.LOGGED_IN] ?: false }
    val lastUsername: Flow<String?> = store.data.map { it[AppKeys.LAST_USERNAME] }

    suspend fun setLastDevice(name: String) {
        store.edit { it[AppKeys.LAST_DEVICE] = name }
    }

    val lastDevice: Flow<String?> = store.data.map { it[AppKeys.LAST_DEVICE] }

}
