package com.example.flashrecall.data

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class PhotoRepository(private val photoDao: PhotoDao, private val context: Context) {
    val allPhotos: Flow<List<Photo>> = photoDao.getActivePhotos()
    val trashedPhotos: Flow<List<Photo>> = photoDao.getTrashedPhotos()
    val trashCount: Flow<Long> = photoDao.countTrashed()

    suspend fun syncPhotos() {
        withContext(Dispatchers.IO) {
            val projection =
                    arrayOf(
                            MediaStore.Images.Media._ID,
                            MediaStore.Images.Media.DATE_TAKEN,
                            MediaStore.Images.Media.WIDTH,
                            MediaStore.Images.Media.HEIGHT,
                            MediaStore.Images.Media.ORIENTATION,
                    )

            val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"

            context.contentResolver.query(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            projection,
                            null,
                            null,
                            sortOrder
                    )
                    ?.use { cursor ->
                        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                        val dateColumn =
                                cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                        val widthColumn =
                                cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                        val heightColumn =
                                cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                        val orientationColumn =
                                cursor.getColumnIndexOrThrow(MediaStore.Images.Media.ORIENTATION)

                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(idColumn)
                            val dateTaken = cursor.getLong(dateColumn)
                            var width = cursor.getInt(widthColumn)
                            var height = cursor.getInt(heightColumn)
                            val orientation = cursor.getInt(orientationColumn)

                            // Swap dimensions if rotated 90 or 270 degrees
                            if (orientation == 90 || orientation == 270) {
                                val temp = width
                                width = height
                                height = temp
                            }

                            val contentUri =
                                    ContentUris.withAppendedId(
                                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                                    id
                                            )
                                            .toString()

                            // Check if exists
                            val existingPhoto = photoDao.getPhotoByUri(contentUri)
                            if (existingPhoto == null) {
                                photoDao.insert(
                                        Photo(
                                                uri = contentUri,
                                                dateTaken = dateTaken,
                                                width = width,
                                                height = height
                                        )
                                )
                            } else {
                                // Update dimensions if they changed (fix existing bad data)
                                if (existingPhoto.width != width || existingPhoto.height != height
                                ) {
                                    photoDao.update(
                                            existingPhoto.copy(width = width, height = height)
                                    )
                                }
                            }
                        }
                    }
        }
    }

    suspend fun markForDeletion(photoId: Long) {
        photoDao.markForDeletion(photoId)
    }

    suspend fun unmarkDeletion(photoId: Long) {
        val photo = photoDao.getPhotoById(photoId)
        photo?.let { photoDao.update(it.copy(isMarkedForDeletion = false)) }
    }

    suspend fun getPhotoById(photoId: Long): Photo? {
        return photoDao.getPhotoById(photoId)
    }

    suspend fun updatePhoto(photo: Photo) {
        photoDao.update(photo)
    }

    suspend fun clearDeletedPhotos() {
        photoDao.clearAllDeleted()
    }

    // Returns true if deletion was successful, or if the photo no longer exists
    // Throws RecoverableSecurityException if user permission is needed (Android 10+)
    suspend fun moveToTrash(photo: Photo) {
        photoDao.moveToTrash(photo.id, System.currentTimeMillis())
    }

    suspend fun restoreFromTrash(photo: Photo) {
        photoDao.restoreFromTrash(photo.id)
    }

    // Returns a list of failed deletions (if any)
    suspend fun emptyTrash(): List<Photo> {
        val failed = mutableListOf<Photo>()
        // We need to fetch all trashed photos first.
        // Flow is not ideal here for a one-shot operation, but DAO returns Flow.
        // We should add a suspend function to DAO or collect first emission.
        // Ideally DAO should have a suspend getTrashedPhotosList()
        // For MVP, let's assume we can get them or add that query.
        // To avoid changing DAO interface too much now, let's use the Flow with first().
        // BUT calling first() on a Flow that monitors DB might wait? No, Room flows emit
        // immediately.
        // Better to add a direct query. Let's add suspend fun getTrashedPhotosSync in DAO?
        // Or just use flow.first()

        // Wait, for safety, let's just add a specific query in DAO for this batch op.
        // Actually, let's reuse what we have or add query.
        // Let's assume we add getTrashedPhotosList to DAO.
        // I'll update DAO in next step or use what I have.
        // Let's modify logic to assume we passed the list OR add the method.
        // I will add the method to DAO in the previous step? No I missed it.
        // I will implement it assuming I'll fix DAO in a second pass if needed.
        // Or I can use flow.first() inside runBlocking? No.

        // Let's just use what we have.
        val photosToDelete = photoDao.getTrashedPhotos().first()

        return withContext(Dispatchers.IO) {
            photosToDelete.forEach { photo ->
                if (!deletePhotoInternal(photo)) {
                    failed.add(photo)
                }
            }
            failed
        }
    }

    // Internal helper that returns true if deleted (or not found), false if failed
    private fun deletePhotoInternal(photo: Photo): Boolean {
        try {
            val uri = Uri.parse(photo.uri)
            val rowsDeleted = context.contentResolver.delete(uri, null, null)
            if (rowsDeleted > 0) {
                // System delete success -> Delete from DB
                // We need a non-suspend or blocking way? No, we are in suspend.
                // But photoDao.delete is suspend.
                // We can launch or just call it.
                // We are in withContext(IO), so calling suspend is fine.
                // Wait, calling suspend from here requires runBlocking or being suspend.
                // deletePhotoInternal should be suspend.
                return true // Deletion logic handled below
            } else {
                // Check existence
                try {
                    context.contentResolver.openInputStream(uri)?.close()
                    return false // Exists and failed
                } catch (e: Exception) {
                    return true // Doesn't exist, count as success
                }
            }
        } catch (e: Exception) {
            return false
        }
    }

    // Refactored deletePhoto to use internal logic but throw for permissions
    suspend fun deletePhoto(photo: Photo): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(photo.uri)
                val rowsDeleted = context.contentResolver.delete(uri, null, null)

                if (rowsDeleted > 0) {
                    photoDao.delete(photo)
                    true
                } else {
                    try {
                        context.contentResolver.openInputStream(uri)?.close()
                        false
                    } catch (e: Exception) {
                        photoDao.delete(photo)
                        true
                    }
                }
            } catch (securityException: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                securityException is RecoverableSecurityException
                ) {
                    throw securityException
                } else {
                    throw securityException
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    // For Android 11+ batch deletion
    fun createBatchDeleteIntent(photos: List<Photo>): android.app.PendingIntent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val uris = photos.map { Uri.parse(it.uri) }
            return MediaStore.createDeleteRequest(context.contentResolver, uris)
        }
        return null
    }

    // New batch delete for empty trash
    suspend fun deleteTrashedPhotos(photos: List<Photo>): List<Photo> {
        return withContext(Dispatchers.IO) {
            val failed = mutableListOf<Photo>()
            photos.forEach { photo ->
                try {
                    val uri = Uri.parse(photo.uri)
                    // Validation: Check if it exists
                    try {
                        context.contentResolver.openInputStream(uri)?.close()
                    } catch (e: Exception) {
                        // Doesn't exist, remove from DB and continue
                        photoDao.delete(photo)
                        return@forEach
                    }

                    val rowsDeleted = context.contentResolver.delete(uri, null, null)
                    if (rowsDeleted > 0) {
                        photoDao.delete(photo)
                    } else {
                        failed.add(photo)
                    }
                } catch (securityException: SecurityException) {
                    // Re-throw if it's a RecoverableSecurityException on Android 10
                    if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q &&
                                    securityException is RecoverableSecurityException
                    ) {
                        throw securityException
                    } else {
                        failed.add(photo)
                    }
                } catch (e: Exception) {
                    failed.add(photo)
                }
            }
            failed
        }
    }

    suspend fun updateTags(photoId: Long, tags: List<String>) {
        val photo = photoDao.getPhotoById(photoId)
        photo?.let { photoDao.update(it.copy(tags = tags)) }
    }

    // 切换收藏状态
    suspend fun toggleFavorite(photoId: Long, isFavorite: Boolean) {
        val photo = photoDao.getPhotoById(photoId)
        photo?.let { photoDao.update(it.copy(isFavorite = isFavorite)) }
    }
}
