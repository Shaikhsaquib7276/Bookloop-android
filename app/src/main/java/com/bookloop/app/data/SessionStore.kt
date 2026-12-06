package com.bookloop.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.sessionDataStore by preferencesDataStore(name = "bookloop_session")

class SessionStore(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val usernameKey = stringPreferencesKey("username")
    private val emailKey = stringPreferencesKey("email")

    suspend fun save(payload: TokenPayload) {
        context.sessionDataStore.edit { prefs ->
            prefs[accessKey] = payload.accessToken
            prefs[refreshKey] = payload.refreshToken
            prefs[usernameKey] = payload.user.username
            prefs[emailKey] = payload.user.email
        }
    }

    suspend fun accessToken(): String? = context.sessionDataStore.data.first()[accessKey]
    suspend fun refreshToken(): String? = context.sessionDataStore.data.first()[refreshKey]
    suspend fun username(): String? = context.sessionDataStore.data.first()[usernameKey]
    suspend fun email(): String? = context.sessionDataStore.data.first()[emailKey]

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
