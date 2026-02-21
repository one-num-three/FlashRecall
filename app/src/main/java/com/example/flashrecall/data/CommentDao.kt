package com.example.flashrecall.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE photoId = :photoId ORDER BY createdAt DESC")
    fun getCommentsForPhoto(photoId: Long): Flow<List<Comment>>

    @Insert suspend fun insert(comment: Comment): Long

    @Delete suspend fun delete(comment: Comment)

    @Query("DELETE FROM comments WHERE photoId = :photoId")
    suspend fun deleteAllForPhoto(photoId: Long)
}
