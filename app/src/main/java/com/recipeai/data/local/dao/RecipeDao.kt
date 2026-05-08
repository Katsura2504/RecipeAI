package com.recipeai.data.local.dao

import androidx.room.*
import com.recipeai.data.local.entities.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM recipes WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAllRecipes(userId: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: String): RecipeEntity?

    @Query("SELECT * FROM recipes WHERE isFavourite = 1 AND userId = :userId ORDER BY updatedAt DESC")
    fun getFavouriteRecipes(userId: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE (title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%') AND userId = :userId")
    fun searchRecipes(query: String, userId: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE category = :category AND userId = :userId")
    fun getRecipesByCategory(category: String, userId: String): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteRecipeById(id: String)

    @Query("UPDATE recipes SET isFavourite = :isFavourite WHERE id = :id")
    suspend fun toggleFavourite(id: String, isFavourite: Boolean)

    @Query("SELECT COUNT(*) FROM recipes WHERE userId = :userId")
    suspend fun getRecipeCount(userId: String): Int
}
