package com.recipeai.ui.add_edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRecipeScreen(
    recipeId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddEditRecipeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCategoryMenu by remember { mutableStateOf(false) }

    LaunchedEffect(recipeId) { recipeId?.let { viewModel.loadRecipe(it) } }
    LaunchedEffect(uiState.isSaved) { if (uiState.isSaved) onSaved() }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.onImageSelected(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Edit Recipe" else "New Recipe") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp).padding(end = 16.dp))
                    else IconButton(onClick = viewModel::saveRecipe) {
                        Icon(Icons.Default.Save, "Save", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Image picker
            Card(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    val imageModel = uiState.imageUri ?: uiState.existingImageUrl.ifEmpty { null }
                    if (imageModel != null) {
                        AsyncImage(model = imageModel, contentDescription = "Recipe Image", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Surface(color = MaterialTheme.colorScheme.primary.copy(0.6f), modifier = Modifier.fillMaxSize()) {}
                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("Add Photo", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Title
            OutlinedTextField(value = uiState.title, onValueChange = viewModel::onTitleChange, label = { Text("Recipe Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Default.Restaurant, null) })

            // Description
            OutlinedTextField(value = uiState.description, onValueChange = viewModel::onDescriptionChange, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4)

            // Category dropdown
            ExposedDropdownMenuBox(expanded = showCategoryMenu, onExpandedChange = { showCategoryMenu = it }) {
                OutlinedTextField(
                    value = uiState.category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                    viewModel.categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = { viewModel.onCategoryChange(cat); showCategoryMenu = false })
                    }
                }
            }

            // Numeric row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField("Servings", uiState.servings, { viewModel.onServingsChange(it) }, Modifier.weight(1f))
                NumberField("Prep (min)", uiState.prepTimeMinutes, { viewModel.onPrepTimeChange(it) }, Modifier.weight(1f))
                NumberField("Cook (min)", uiState.cookTimeMinutes, { viewModel.onCookTimeChange(it) }, Modifier.weight(1f))
            }
            NumberField("Calories (kcal)", uiState.calories, { viewModel.onCaloriesChange(it) }, Modifier.fillMaxWidth())

            // Ingredients
            SectionHeader("Ingredients") { viewModel.addIngredient() }
            uiState.ingredients.forEachIndexed { i, ingredient ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ingredient, onValueChange = { viewModel.onIngredientChange(i, it) }, label = { Text("Ingredient ${i + 1}") }, modifier = Modifier.weight(1f), singleLine = true)
                    if (uiState.ingredients.size > 1) {
                        IconButton(onClick = { viewModel.removeIngredient(i) }) { Icon(Icons.Default.RemoveCircleOutline, "Remove", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }

            // Steps
            SectionHeader("Instructions") { viewModel.addStep() }
            uiState.steps.forEachIndexed { i, step ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp).padding(top = 16.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text("${i + 1}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelMedium) }
                    }
                    OutlinedTextField(value = step, onValueChange = { viewModel.onStepChange(i, it) }, label = { Text("Step ${i + 1}") }, modifier = Modifier.weight(1f), minLines = 2)
                    if (uiState.steps.size > 1) {
                        IconButton(onClick = { viewModel.removeStep(i) }, modifier = Modifier.padding(top = 8.dp)) { Icon(Icons.Default.RemoveCircleOutline, "Remove", tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }

            // Error
            uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            // Save button
            Button(
                onClick = viewModel::saveRecipe,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                else Text("Save Recipe", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String, onAdd: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        IconButton(onClick = onAdd) { Icon(Icons.Default.AddCircleOutline, "Add", tint = MaterialTheme.colorScheme.primary) }
    }
}

@Composable
private fun NumberField(label: String, value: Int, onValueChange: (Int) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = if (value == 0) "" else value.toString(),
        onValueChange = { onValueChange(it.toIntOrNull() ?: 0) },
        label = { Text(label) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}
