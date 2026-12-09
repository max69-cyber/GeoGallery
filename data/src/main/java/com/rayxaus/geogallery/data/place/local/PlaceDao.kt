package com.rayxaus.geogallery.data.place.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Query(
        """
        SELECT 
            p.*, 
            (
                SELECT COUNT(*)
                FROM photos
                WHERE place_id = p.id AND deleted_at IS NULL
            ) AS photoCount,
            (
                SELECT local_path 
                FROM photos 
                WHERE place_id = p.id AND deleted_at IS NULL 
                ORDER BY created_at DESC, id 
                LIMIT 1
            ) AS coverPath 
        FROM places AS p 
        WHERE p.deleted_at IS NULL 
        ORDER BY p.updated_at DESC, p.id
    """
    )
    fun observeAll(): Flow<List<PlaceSummaryRow>>

    @Query(
        """
        SELECT 
            p.*, 
            (
                SELECT COUNT(*)
                FROM photos
                WHERE place_id = p.id AND deleted_at IS NULL
            ) AS photoCount,
            (
                SELECT local_path 
                FROM photos 
                WHERE place_id = p.id AND deleted_at IS NULL 
                ORDER BY created_at DESC, id 
                LIMIT 1
            ) AS coverPath 
        FROM places AS p 
        WHERE p.id = :id AND p.deleted_at IS NULL 
    """
    )
    fun observeById(id: String): Flow<PlaceSummaryRow?>

    @Query("SELECT * FROM places WHERE deleted_at IS NULL")
    suspend fun getList(): List<PlaceEntity>

    /** includes tombstoned places (`deleted_at != null`) */
    @Query("SELECT * FROM places WHERE id = :id")
    suspend fun getById(id: String): PlaceEntity?

    @Insert
    suspend fun insert(place: PlaceEntity)

    // TODO: set sync_status = PENDING together with updated_at
    @Query("UPDATE places SET name = :name, updated_at = :updatedAt WHERE id = :id AND deleted_at IS NULL")
    suspend fun rename(id: String, name: String?, updatedAt: Long)
}