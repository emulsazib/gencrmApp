package com.gencrm.android.data.storage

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

object AuthManager {
    private const val TOKEN_KEY = "auth_token"
    private const val USER_ID_KEY = "user_id"
    private const val USER_EMAIL_KEY = "user_email"
    private const val USER_NAME_KEY = "user_name"
    
    private val tokenKey = stringPreferencesKey(TOKEN_KEY)
    private val userIdKey = stringPreferencesKey(USER_ID_KEY)
    private val userEmailKey = stringPreferencesKey(USER_EMAIL_KEY)
    private val userNameKey = stringPreferencesKey(USER_NAME_KEY)
    
    suspend fun saveToken(context: Context, token: String) {
        context.dataStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }
    
    suspend fun saveUser(context: Context, userId: String, email: String, name: String?) {
        context.dataStore.edit { preferences ->
            preferences[userIdKey] = userId
            preferences[userEmailKey] = email
            preferences[userNameKey] = name ?: ""
        }
    }
    
    suspend fun getToken(context: Context): String? {
        return context.dataStore.data.first()[tokenKey]
    }
    
    fun getTokenFlow(context: Context): Flow<String?> {
        return context.dataStore.data.map { it[tokenKey] }
    }
    
    suspend fun getUserEmail(context: Context): String? {
        return context.dataStore.data.first()[userEmailKey]
    }
    
    suspend fun getUserName(context: Context): String? {
        return context.dataStore.data.first()[userNameKey]
    }
    
    suspend fun isAuthenticated(context: Context): Boolean {
        return getToken(context) != null
    }
    
    suspend fun clearAuth(context: Context) {
        context.dataStore.edit { preferences ->
            preferences.remove(tokenKey)
            preferences.remove(userIdKey)
            preferences.remove(userEmailKey)
            preferences.remove(userNameKey)
        }
    }
}

