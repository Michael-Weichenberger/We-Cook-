package com.example.wecook.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteEntity::class], version = 2, exportSchema = false)
abstract class WeCookDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    companion object {
        // Version 1 hat Zutaten als unlesbaren Text gespeichert. Diese Daten lassen sich
        // nicht retten, deshalb beginnt Version 2 mit einer leeren Tabelle.
        fun create(context: Context): WeCookDatabase =
            Room.databaseBuilder(context.applicationContext, WeCookDatabase::class.java, "recipe_database")
                .fallbackToDestructiveMigration()
                .build()
    }
}
