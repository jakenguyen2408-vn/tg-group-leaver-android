package com.jakenguyen2408vn.telegramgroupleaver.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecureStorage(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "tgl_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    var apiId: String?
        get() = prefs.getString(KEY_API_ID, null)
        set(value) = prefs.edit().putString(KEY_API_ID, value).apply()

    var apiHash: String?
        get() = prefs.getString(KEY_API_HASH, null)
        set(value) = prefs.edit().putString(KEY_API_HASH, value).apply()

    fun hasCredentials(): Boolean = !apiId.isNullOrBlank() && !apiHash.isNullOrBlank()

    fun clearAll() = prefs.edit().clear().apply()

    companion object {
        private const val KEY_API_ID = "api_id"
        private const val KEY_API_HASH = "api_hash"
    }
}
