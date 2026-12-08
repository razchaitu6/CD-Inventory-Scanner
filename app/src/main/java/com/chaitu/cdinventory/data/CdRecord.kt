package com.chaitu.cdinventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cd_records")
data class CdRecord(@PrimaryKey(autoGenerate = true) val id: Long = 0, val cdNumber: String, val title: String, val contentDetails: String, val category: String = "", val remarks: String = "", val sourceText: String = "", val createdAt: Long = System.currentTimeMillis())
