package com.recipeai.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.recipeai.BuildConfig
import com.recipeai.data.local.dao.ChatMessageDao
import com.recipeai.data.local.entities.ChatMessageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) {

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text(
                """
                You are ChefAI, a friendly and knowledgeable culinary assistant built into the RecipeAI app.
                You help users:
                - Suggest recipes based on ingredients they have
                - Explain cooking techniques and tips
                - Adapt recipes for dietary needs (vegan, gluten-free, keto, etc.)
                - Provide nutritional information and calorie estimates
                - Answer any cooking-related questions
                
                Keep your responses friendly, concise, and practical.
                When suggesting recipes, include key ingredients and a brief method.
                Format lists with bullet points for readability.
                """.trimIndent()
            )
        }
    )

    private var chatSession = model.startChat()

    val chatHistory: Flow<List<com.recipeai.data.ChatMessage>> =
        chatMessageDao.getAllMessages().map { list -> list.map { it.toDomain() } }

    private fun com.recipeai.data.local.entities.ChatMessageEntity.toDomain() =
        com.recipeai.data.ChatMessage(id, content, isFromUser, timestamp)

    suspend fun sendMessage(userMessage: String): Result<String> = runCatching {
        // Save user message to DB
        chatMessageDao.insertMessage(
            ChatMessageEntity(content = userMessage, isFromUser = true)
        )

        // Get AI response
        val response = chatSession.sendMessage(userMessage)
        val aiText = response.text ?: "Sorry, I couldn't generate a response. Please try again."

        // Save AI response to DB
        chatMessageDao.insertMessage(
            ChatMessageEntity(content = aiText, isFromUser = false)
        )

        aiText
    }

    suspend fun suggestRecipesFromIngredients(ingredients: List<String>): Result<String> {
        val prompt = "I have these ingredients: ${ingredients.joinToString(", ")}. " +
                "What recipes can I make? Please suggest 3 recipes with ingredients and brief steps."
        return sendMessage(prompt)
    }

    suspend fun getRecipeNutrition(recipeTitle: String, ingredients: List<String>): Result<String> {
        val prompt = "For the recipe '$recipeTitle' with ingredients: ${ingredients.joinToString(", ")}, " +
                "please provide a brief nutritional summary including estimated calories, protein, carbs, and fat per serving."
        return sendMessage(prompt)
    }

    suspend fun adaptRecipeForDiet(recipeTitle: String, dietaryNeed: String, ingredients: List<String>): Result<String> {
        val prompt = "How can I adapt the recipe '$recipeTitle' (ingredients: ${ingredients.joinToString(", ")}) " +
                "to be $dietaryNeed? Please suggest specific substitutions."
        return sendMessage(prompt)
    }

    suspend fun clearChatHistory() {
        chatMessageDao.clearAllMessages()
        chatSession = model.startChat() // reset session
    }
}
