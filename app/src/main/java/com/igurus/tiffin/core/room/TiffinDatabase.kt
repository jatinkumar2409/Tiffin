package com.igurus.tiffin.core.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Main Room database for local Tiffin app persistence.
 */
@Database(
    entities = [
        User::class,
        Subscription::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TiffinDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun subscriptionDao(): SubscriptionDao

    companion object {
        const val DATABASE_NAME = "tiffin.db"

        fun build(context: Context): TiffinDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                TiffinDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
