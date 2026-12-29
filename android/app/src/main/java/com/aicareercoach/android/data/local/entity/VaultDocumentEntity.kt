package com.aicareercoach.android.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "vault_documents", indices = [Index(value = ["createdAt"])])
data class VaultDocumentEntity(
    @PrimaryKey val id: String,
    val encryptedTitle: ByteArray,
    val encryptedFileName: ByteArray,
    val mimeType: String,
    val createdAt: Long,
)
