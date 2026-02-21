package com.example.flashrecall.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey
    val name: String,
    val type: TagType = TagType.USER_DEFINED
)

enum class TagType {
    PRESET, // Life, Career, Inspiration, Literature
    USER_DEFINED
}
