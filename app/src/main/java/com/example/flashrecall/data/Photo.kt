package com.example.flashrecall.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photos")
data class Photo(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val uri: String,
        val dateTaken: Long,
        val width: Int = 0,
        val height: Int = 0,
        val isMarkedForDeletion: Boolean = false,
        val comment: String? = null,
        val tags: List<String> = emptyList(), // Simplified tags for MVP
        val isTrashed: Boolean = false,
        val trashedAt: Long? = null,
        val isFavorite: Boolean = false
)
