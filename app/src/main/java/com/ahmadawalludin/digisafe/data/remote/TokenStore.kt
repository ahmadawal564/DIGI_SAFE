package com.ahmadawalludin.digisafe.data.remote

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

// Satu-satunya DataStore untuk token. Harus dideklarasikan di tingkat file (hanya sekali).
private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "digisafe_auth")

/**
 * Menyimpan token login dari server di DataStore (folder privat aplikasi).
 * Yang disimpan hanya token dan waktu kedaluwarsanya. Kata sandi TIDAK PERNAH disimpan.
 * Folder ini dikecualikan dari backup (lihat backup_rules.xml dan data_extraction_rules.xml).
 * Keputusan token masih berlaku atau tidak tetap ada di server (masa berlaku 30 hari).
 */
class TokenStore(context: Context) {

    private val dataStore = context.applicationContext.authDataStore

    private val safeData: Flow<Preferences> = dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    /** Token saat ini, atau null jika belum masuk / sudah keluar. */
    val tokenFlow: Flow<String?> = safeData.map { it[KEY_TOKEN]?.takeIf { t -> t.isNotBlank() } }

    suspend fun token(): String? = tokenFlow.first()

    suspend fun expiresAt(): String? = safeData.map { it[KEY_EXPIRES_AT] }.first()

    suspend fun save(token: String, expiresAt: String) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_EXPIRES_AT] = expiresAt
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_EXPIRES_AT)
        }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("auth_token")
        val KEY_EXPIRES_AT = stringPreferencesKey("auth_expires_at")
    }
}
