package com.recipeai.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val ingredients: String,       // JSON-serialised list
    val steps: String,             // JSON-serialised list
    val imageUrl: String = "",
    val localImagePath: String = "",
    val category: String = "General",
    val servings: Int = 2,
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val calories: Int = 0,
    val isFavourite: Boolean = false,
    val isLocalOnly: Boolean = false,  // not yet synced to Firestore
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val userId: String = ""
)
