package com.aicareercoach.android.data.local

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.aicareercoach.android.data.local.dao.VaultDocumentDao
import com.aicareercoach.android.data.local.entity.VaultDocumentEntity
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureVaultStore(
    private val context: Context,
    private val dao: VaultDocumentDao,
) {
    suspend fun add(uri: Uri, title: String, mimeType: String): String {
        require(title.isNotBlank()) { "Document label is required." }
        val id = UUID.randomUUID().toString()
        val vaultDirectory = File(context.filesDir, "vault").apply { mkdirs() }
        val encryptedFile = File(vaultDirectory, "$id.bin")
        try {
            val source = context.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Unable to read the selected document.")
            source.use { input ->
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
                FileOutputStream(encryptedFile).use { output ->
                    output.write(cipher.iv)
                    CipherOutputStream(BufferedOutputStream(output), cipher).use { encrypted ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= MAX_DOCUMENT_BYTES) {
                                "Vault documents must be 20 MB or smaller."
                            }
                            encrypted.write(buffer, 0, count)
                        }
                    }
                }
            }
            dao.insert(
                VaultDocumentEntity(
                    id = id,
                    encryptedTitle = encryptMetadata(title),
                    encryptedFileName = encryptMetadata("$id.bin"),
                    mimeType = mimeType,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        } catch (error: Exception) {
            encryptedFile.delete()
            throw error
        }
        return id
    }

    suspend fun remove(id: String) {
        val encryptedFile = File(File(context.filesDir, "vault"), "$id.bin")
        if (encryptedFile.exists() && !encryptedFile.delete()) {
            throw IllegalStateException("Could not remove the encrypted vault document.")
        }
        dao.deleteById(id)
    }

    private fun encryptMetadata(value: String): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        return cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
    }

    fun decryptTitle(encryptedTitle: ByteArray): String {
        require(encryptedTitle.size > IV_LENGTH) { "Encrypted title is invalid." }
        val iv = encryptedTitle.copyOfRange(0, IV_LENGTH)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(TAG_BITS, iv))
        return cipher.doFinal(encryptedTitle, IV_LENGTH, encryptedTitle.size - IV_LENGTH)
            .toString(Charsets.UTF_8)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "career_coach_private_vault"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_LENGTH = 12
        const val TAG_BITS = 128
        const val MAX_DOCUMENT_BYTES = 20L * 1024 * 1024
    }
}
