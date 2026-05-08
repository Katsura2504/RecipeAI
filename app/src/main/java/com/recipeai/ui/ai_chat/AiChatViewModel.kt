package com.recipeai.ui.ai_chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipeai.data.ChatMessage
import com.recipeai.data.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    private val _inputText = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AiChatUiState> = combine(
        geminiRepository.chatHistory,
        _inputText,
        _isLoading,
        _error
    ) { messages, input, loading, error ->
        AiChatUiState(messages, input, loading, error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AiChatUiState())

    fun onInputChange(text: String) { _inputText.value = text }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isBlank() || _isLoading.value) return
        _inputText.value = ""
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            geminiRepository.sendMessage(text)
                .onFailure { e -> _error.value = e.message ?: "Failed to get response" }
            _isLoading.value = false
        }
    }

    fun suggestFromIngredients(ingredients: String) {
        val list = ingredients.split(",").map { it.trim() }.filter { it.isNotBlank() }
        if (list.isEmpty()) return
        _isLoading.value = true
        viewModelScope.launch {
            geminiRepository.suggestRecipesFromIngredients(list)
                .onFailure { e -> _error.value = e.message }
            _isLoading.value = false
        }
    }

    fun clearHistory() {
        viewModelScope.launch { geminiRepository.clearChatHistory() }
    }
}
