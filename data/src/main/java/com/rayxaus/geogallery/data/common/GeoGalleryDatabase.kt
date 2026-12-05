package com.rayxaus.geogallery.data.common

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rayxaus.geogallery.data.photo.local.PhotoDao
import com.rayxaus.geogallery.data.photo.local.PhotoEntity
import com.rayxaus.geogallery.data.place.local.PlaceDao
import com.rayxaus.geogallery.data.place.local.PlaceEntity

@Database(entities = [PlaceEntity::class, PhotoEntity::class], version = 2)
abstract class GeoGalleryDatabase : RoomDatabase() {

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_photos_created_at` ON `photos` (`created_at`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_photos_place_id_created_at` ON `photos` (`place_id`, `created_at`)")
                db.execSQL("DROP INDEX IF EXISTS `index_photos_place_id`")
            }
        }
    }

    abstract fun placeDao(): PlaceDao
    abstract fun photoDao(): PhotoDao
}