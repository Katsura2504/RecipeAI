package com.recipeai.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.recipeai.data.*
import com.recipeai.data.local.dao.RecipeDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) {

    private val currentUserId get() = auth.currentUser?.uid ?: ""

    // ── Local reads (Room, offline-first) ───────────────────────────────────

    fun getAllRecipes(): Flow<List<Recipe>> =
        recipeDao.getAllRecipes(currentUserId).map { list -> list.map { it.toDomain() } }

    fun getFavouriteRecipes(): Flow<List<Recipe>> =
        recipeDao.getFavouriteRecipes(currentUserId).map { list -> list.map { it.toDomain() } }

    fun searchRecipes(query: String): Flow<List<Recipe>> =
        recipeDao.searchRecipes(query, currentUserId).map { list -> list.map { it.toDomain() } }

    fun getRecipesByCategory(category: String): Flow<List<Recipe>> =
        recipeDao.getRecipesByCategory(category, currentUserId).map { list -> list.map { it.toDomain() } }

    suspend fun getRecipeById(id: String): Recipe? = recipeDao.getRecipeById(id)?.toDomain()

    // ── Write operations ─────────────────────────────────────────────────────

    suspend fun saveRecipe(recipe: Recipe, imageUri: Uri? = null): Result<Recipe> = runCatching {
        val uid = currentUserId
        val updatedRecipe = recipe.copy(
            userId = uid,
            updatedAt = System.currentTimeMillis()
        )

        // 1. Upload image if provided
        val withImage = if (imageUri != null) {
            val imageUrl = uploadImage(imageUri, updatedRecipe.id)
            updatedRecipe.copy(imageUrl = imageUrl, localImagePath = imageUri.toString())
        } else updatedRecipe

        // 2. Save to Room (offline-first)
        recipeDao.insertRecipe(withImage.toEntity())

        // 3. Sync to Firestore
        if (uid.isNotEmpty()) {
            firestore.collection("users").document(uid)
                .collection("recipes").document(withImage.id)
                .set(withImage.toFirestoreMap())
                .await()
        }

        withImage
    }

    suspend fun deleteRecipe(recipe: Recipe): Result<Unit> = runCatching {
        // Delete locally
        recipeDao.deleteRecipeById(recipe.id)

        // Delete image from Storage
        if (recipe.imageUrl.isNotEmpty() && recipe.imageUrl.startsWith("https://")) {
            try { storage.getReferenceFromUrl(recipe.imageUrl).delete().await() } catch (_: Exception) {}
        }

        // Delete from Firestore
        val uid = currentUserId
        if (uid.isNotEmpty()) {
            firestore.collection("users").document(uid)
                .collection("recipes").document(recipe.id)
                .delete().await()
        }
    }

    suspend fun toggleFavourite(id: String, isFavourite: Boolean) {
        recipeDao.toggleFavourite(id, isFavourite)
        val uid = currentUserId
        if (uid.isNotEmpty()) {
            try {
                firestore.collection("users").document(uid)
                    .collection("recipes").document(id)
                    .update("isFavourite", isFavourite)
                    .await()
            } catch (_: Exception) {}
        }
    }

    // ── Firestore sync ───────────────────────────────────────────────────────

    suspend fun syncFromFirestore(): Result<Unit> = runCatching {
        val uid = currentUserId
        if (uid.isEmpty()) return@runCatching

        val snapshot = firestore.collection("users").document(uid)
            .collection("recipes")
            .get().await()

        val recipes = snapshot.documents.mapNotNull { doc ->
            @Suppress("UNCHECKED_CAST")
            (doc.data as? Map<String, Any>)?.toRecipe()
        }
        recipeDao.insertRecipes(recipes.map { it.toEntity() })
    }

    // ── Image upload ─────────────────────────────────────────────────────────

    private suspend fun uploadImage(uri: Uri, recipeId: String): String {
        val ref = storage.reference.child("recipes/$currentUserId/$recipeId/${UUID.randomUUID()}.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }
}
