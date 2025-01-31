package com.example.wecook.data.local


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [FavoriteRecipe::class], version = 1)
abstract class RecipeDatabase : RoomDatabase() {
    abstract val dao: RecipeDao

}

private lateinit var dbInstance: RecipeDatabase

fun getDatabase(context: Context): RecipeDatabase {
    synchronized(RecipeDatabase::class.java) {
        if (!::dbInstance.isInitialized) {
            dbInstance = Room.databaseBuilder(
                context = context,
                klass = RecipeDatabase::class.java,
                name = "recipe_database"
            ).build()
        }
        return dbInstance
    }
}

