package com.rayxaus.geogallery.data.photo.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos WHERE deleted_at IS NULL ORDER BY created_at DESC, id ASC")
    fun observeAll(): Flow<List<PhotoEntity>>

    @Query(
        """
        SELECT * FROM photos 
        WHERE place_id = :placeId AND deleted_at IS NULL
        ORDER BY created_at DESC, id ASC
    """
    )
    fun observeByPlace(placeId: String): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE id = :id")
    suspend fun getById(id: String): PhotoEntity?

    @Insert
    suspend fun insert(photo: PhotoEntity)
}