package com.example.flashrecall.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos ORDER BY dateTaken DESC") fun getAllPhotos(): Flow<List<Photo>>

    @Query(
            "SELECT * FROM photos WHERE isMarkedForDeletion = 0 AND isTrashed = 0 ORDER BY dateTaken DESC"
    )
    fun getActivePhotos(): Flow<List<Photo>>

    @Query("SELECT * FROM photos WHERE isTrashed = 1 ORDER BY trashedAt DESC")
    fun getTrashedPhotos(): Flow<List<Photo>>

    @Query("SELECT COUNT(*) FROM photos WHERE isTrashed = 1") fun countTrashed(): Flow<Long>

    @Query("SELECT * FROM photos WHERE id = :id") suspend fun getPhotoById(id: Long): Photo?

    @Query("SELECT * FROM photos WHERE uri = :uri LIMIT 1")
    suspend fun getPhotoByUri(uri: String): Photo?

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(photo: Photo): Long

    @Update suspend fun update(photo: Photo)

    @Query("UPDATE photos SET isMarkedForDeletion = 1 WHERE id = :photoId")
    suspend fun markForDeletion(photoId: Long)

    @Query("UPDATE photos SET isTrashed = 1, trashedAt = :timestamp WHERE id = :photoId")
    suspend fun moveToTrash(photoId: Long, timestamp: Long)

    @Query("UPDATE photos SET isTrashed = 0, trashedAt = NULL WHERE id = :photoId")
    suspend fun restoreFromTrash(photoId: Long)

    @Query("DELETE FROM photos WHERE isMarkedForDeletion = 1") suspend fun clearAllDeleted()

    @androidx.room.Delete suspend fun delete(photo: Photo)
}
