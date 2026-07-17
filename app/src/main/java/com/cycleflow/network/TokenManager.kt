package com.cycleflow.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
    }

    val token: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }

    val userEmail: Flow<String?> = context.dataStore.data.map { it[EMAIL_KEY] }

    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID_KEY] }

    suspend fun saveToken(token: String, email: String, userId: Int) {
        context.dataStore.edit {
            it[TOKEN_KEY] = token
            it[EMAIL_KEY] = email
            it[USER_ID_KEY] = userId.toString()
        }
    }

    suspend fun getTokenSync(): String? = context.dataStore.data.first()[TOKEN_KEY]

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
