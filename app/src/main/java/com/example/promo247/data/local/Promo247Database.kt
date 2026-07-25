package com.example.promo247.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ListingEntity::class,
        OrderEntity::class,
        SavedItemEntity::class,
        UserWalletEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class Promo247Database : RoomDatabase() {
    abstract fun promoDao(): Promo247Dao

    companion object {
        @Volatile
        private var INSTANCE: Promo247Database? = null

        fun getDatabase(context: Context): Promo247Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Promo247Database::class.java,
                    "promo247_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
