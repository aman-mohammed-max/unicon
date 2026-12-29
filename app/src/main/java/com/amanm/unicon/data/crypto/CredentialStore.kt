package com.amanm.unicon.data.crypto

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface CredentialStore {
    fun saveSecret(providerId: String, secret: String)
    fun getSecret(providerId: String): String?
    fun removeSecret(providerId: String)
    fun hasSecret(providerId: String): Boolean
}

@Serializable
private data class EncryptedCredentialRecord(
    val ivBase64: String,
    val cipherBase64: String
)

/**
 * Encrypts AI provider API keys and OAuth tokens using AndroidKeyStore AES-GCM.
 * Stored strictly locally in filesDir and excluded from backups.
 */
class AndroidKeystoreCredentialStore(context: Context) : CredentialStore {

    private val storeFile = File(context.filesDir, "credentials.enc.json")
    private val json = Json { ignoreUnknownKeys = true }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun loadMap(): MutableMap<String, EncryptedCredentialRecord> {
        if (!storeFile.exists()) return mutableMapOf()
        return runCatching {
            json.decodeFromString<MutableMap<String, EncryptedCredentialRecord>>(storeFile.readText())
        }.getOrElse { mutableMapOf() }
    }

    private fun persistMap(map: Map<String, EncryptedCredentialRecord>) {
        storeFile.writeText(json.encodeToString(map))
    }

    @Synchronized
    override fun saveSecret(providerId: String, secret: String) {
        val trimmed = secret.trim()
        if (trimmed.isEmpty()) {
            removeSecret(providerId)
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))
        val map = loadMap()
        map[providerId] = EncryptedCredentialRecord(
            ivBase64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
            cipherBase64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        )
        persistMap(map)
    }

    @Synchronized
    override fun getSecret(providerId: String): String? {
        val record = loadMap()[providerId] ?: return null
        return runCatching {
            val iv = Base64.decode(record.ivBase64, Base64.NO_WRAP)
            val data = Base64.decode(record.cipherBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        }.getOrNull()
    }

    @Synchronized
    override fun removeSecret(providerId: String) {
        val map = loadMap()
        if (map.remove(providerId) != null) {
            persistMap(map)
        }
    }

    @Synchronized
    override fun hasSecret(providerId: String): Boolean {
        return !getSecret(providerId).isNullOrBlank()
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "unicon_provider_credentials_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
