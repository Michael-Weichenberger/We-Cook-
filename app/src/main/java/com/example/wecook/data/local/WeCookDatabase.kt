package com.example.wecook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteEntity::class], version = 3, exportSchema = false)
abstract class WeCookDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        // Frühere Versionen haben Rezepte einer anderen Quelle gespeichert, deren IDs hier
        // nichts mehr bedeuten. Deshalb beginnt Version 3 mit einer leeren Tabelle.
        fun create(context: Context): WeCookDatabase =
            Room.databaseBuilder(context.applicationContext, WeCookDatabase::class.java, "recipe_database")
                .fallbackToDestructiveMigration()
                .build()
    }
}
