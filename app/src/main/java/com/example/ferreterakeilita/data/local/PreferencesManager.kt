package com.example.ferreterakeilita.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("fk_prefs")

class PreferencesManager private constructor(private val context: Context) {

    companion object {
        private val TOKEN_KEY      = stringPreferencesKey("auth_token")
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
        private val USER_NAME_KEY  = stringPreferencesKey("user_name")
        private val USERNAME_KEY   = stringPreferencesKey("username")
        private val USER_ROLE_KEY  = stringPreferencesKey("user_role")

        const val DEFAULT_URL = "http://192.168.0.101:8000"

        lateinit var instance: PreferencesManager
            private set

        fun init(context: Context) {
            if (!::instance.isInitialized) {
                instance = PreferencesManager(context.applicationContext)
            }
        }
    }

    val token: Flow<String>     = context.dataStore.data.map { it[TOKEN_KEY]      ?: "" }
    val serverUrl: Flow<String> = context.dataStore.data.map { it[SERVER_URL_KEY] ?: DEFAULT_URL }
    val userName: Flow<String>  = context.dataStore.data.map { it[USER_NAME_KEY]  ?: "" }
    val username: Flow<String>  = context.dataStore.data.map { it[USERNAME_KEY]   ?: "" }
    val userRole: Flow<String>  = context.dataStore.data.map { it[USER_ROLE_KEY]  ?: "" }

    val isLoggedIn: Flow<Boolean> = token.map { it.isNotEmpty() }

    suspend fun saveSession(token: String, name: String, username: String, role: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY]      = token
            prefs[USER_NAME_KEY]  = name
            prefs[USERNAME_KEY]   = username
            prefs[USER_ROLE_KEY]  = role
        }
    }

    suspend fun saveServerUrl(url: String) {
        context.dataStore.edit { it[SERVER_URL_KEY] = url }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(USER_NAME_KEY)
            prefs.remove(USERNAME_KEY)
            prefs.remove(USER_ROLE_KEY)
        }
    }

    suspend fun getTokenOnce()     = token.first()
    suspend fun getServerUrlOnce() = serverUrl.first()
    suspend fun getUserNameOnce()  = userName.first()
}
