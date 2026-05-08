package com.recipeai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.recipeai.data.local.dao.ChatMessageDao
import com.recipeai.data.local.dao.RecipeDao
import com.recipeai.data.local.entities.ChatMessageEntity
import com.recipeai.data.local.entities.RecipeEntity

@Database(
    entities = [RecipeEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun chatMessageDao(): ChatMessageDao
}
