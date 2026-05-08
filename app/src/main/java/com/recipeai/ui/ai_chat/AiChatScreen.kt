package com.recipeai.ui.ai_chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipeai.data.ChatMessage
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(
    onBack: () -> Unit,
    viewModel: AiChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var showQuickActions by remember { mutableStateOf(false) }
    var ingredientInput by remember { mutableStateOf("") }
    var showIngredientDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) listState.animateScrollToItem(uiState.messages.size - 1)
    }

    if (showIngredientDialog) {
        AlertDialog(
            onDismissRequest = { showIngredientDialog = false },
            title = { Text("What's in your fridge?") },
            text = {
                Column {
                    Text("Enter ingredients separated by commas", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ingredientInput,
                        onValueChange = { ingredientInput = it },
                        placeholder = { Text("e.g. chicken, rice, garlic, onion") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.suggestFromIngredients(ingredientInput)
                    showIngredientDialog = false
                    ingredientInput = ""
                }) { Text("Get Suggestions") }
            },
            dismissButton = { TextButton(onClick = { showIngredientDialog = false }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.SmartToy, null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(20.dp)) }
                        }
                        Column {
                            Text("ChefAI", fontWeight = FontWeight.Bold)
                            Text("Your AI cooking assistant", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { showQuickActions = !showQuickActions }) { Icon(Icons.Default.MoreVert, "More") }
                    DropdownMenu(expanded = showQuickActions, onDismissRequest = { showQuickActions = false }) {
                        DropdownMenuItem(text = { Text("Suggest from ingredients") }, leadingIcon = { Icon(Icons.Default.Kitchen, null) }, onClick = { showQuickActions = false; showIngredientDialog = true })
                        DropdownMenuItem(text = { Text("Clear chat history") }, leadingIcon = { Icon(Icons.Default.DeleteSweep, null) }, onClick = { showQuickActions = false; viewModel.clearHistory() })
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column {
                    // Quick prompts
                    if (uiState.messages.isEmpty()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("🥗 Healthy meal ideas", "🍕 Quick dinners", "🎂 Baking tips").forEach { prompt ->
                                SuggestionChip(
                                    onClick = { viewModel.onInputChange(prompt.drop(3)); viewModel.sendMessage() },
                                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.inputText,
                            onValueChange = viewModel::onInputChange,
                            placeholder = { Text("Ask ChefAI anything…") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            minLines = 1,
                            maxLines = 4
                        )
                        IconButton(
                            onClick = viewModel::sendMessage,
                            enabled = uiState.inputText.isNotBlank() && !uiState.isLoading,
                            modifier = Modifier.size(48.dp)
                        ) {
                            if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            else Icon(Icons.Default.Send, "Send", tint = if (uiState.inputText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.3f))
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.messages.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 64.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SmartToy, null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary.copy(0.3f))
                            Spacer(Modifier.height(16.dp))
                            Text("Hi! I'm ChefAI 👨‍🍳", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Ask me for recipes, cooking tips, or tap the suggestions below!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                        }
                    }
                }
            }

            items(uiState.messages, key = { it.id }) { message ->
                ChatBubble(message = message)
            }

            if (uiState.isLoading) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        TypingIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.isFromUser
    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(message.timestamp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp).padding(end = 4.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.SmartToy, null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(18.dp)) }
            }
        }
        Column(horizontalAlignment = if (isUser) Alignment.End else Alignment.Start, modifier = Modifier.widthIn(max = 300.dp)) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp, topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clip(RoundedCornerShape(16.dp))
            ) {
                Text(message.content, modifier = Modifier.padding(12.dp), color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
            }
            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(0.4f), modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
        }
    }
}

@Composable
private fun TypingIndicator() {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(3) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(0.5f), modifier = Modifier.size(8.dp)) {}
            }
            Text(" ChefAI is thinking…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
        }
    }
}
