package com.example.wecook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteEntity::class], version = 3, exportSchema = true)
abstract class WeCookDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        // Die Versionen 1 und 2 haben Rezepte einer anderen Quelle gespeichert, deren IDs hier
        // nichts mehr bedeuten; wer von dort kommt, beginnt mit einer leeren Tabelle. Jede
        // Änderung nach Version 3 braucht eine Migration, damit Favoriten erhalten bleiben.
        fun create(context: Context): WeCookDatabase =
            Room.databaseBuilder(context.applicationContext, WeCookDatabase::class.java, "recipe_database")
                .fallbackToDestructiveMigrationFrom(1, 2)
                .build()
    }
}
