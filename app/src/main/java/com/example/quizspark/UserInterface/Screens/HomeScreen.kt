package com.example.quizspark.UserInterface.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizspark.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: QuizViewModel,
    onStartQuiz: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var nameError by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QuizSpark") },
                actions = {
                    TextButton(onClick = onOpenHistory) {
                        Text("History")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Test your knowledge with real trivia questions.", style =
                    MaterialTheme.typography.bodyLarge
            )
            OutlinedTextField(
                value = state.playerName,
                onValueChange = {
                    viewModel.onNameChange(it); nameError =
                    null
                },
                label = { Text("Your name") },
                singleLine = true,
                isError = nameError != null,
                supportingText = { nameError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Category", style = MaterialTheme.typography.titleMedium)
            when {

                state.categoriesLoading -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(
                        modifier =
                            Modifier.size(24.dp)
                    )
                    Text("Loading categories...")
                }

                state.categoriesError != null -> Column {
                    Text(
                        state.categoriesError!!, color =
                            MaterialTheme.colorScheme.error
                    )
                    Button(onClick = viewModel::loadCategories) {
                        Text("Retry")
                    }
                }

                else -> Box {
                    OutlinedButton(
                        onClick = { menuOpen = true }, modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(state.selectedCategory?.name ?: "Any category")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = {
                        menuOpen = false
                    }) {
                        DropdownMenuItem(
                            text = { Text("Any category") },
                            onClick = {
                                viewModel.onCategorySelected(null);
                                menuOpen = false
                            }
                        )
                        state.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    viewModel.onCategorySelected(category); menuOpen = false
                                }
                            )
                        }
                    }
                }
            }
            Text("Difficulty", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("any", "easy", "medium", "hard").forEach { level ->
                    FilterChip(
                        selected = state.difficulty == level,
                        onClick = { viewModel.onDifficultySelected(level) },
                        label = {
                            Text(level.replaceFirstChar {
                                it.uppercase()
                            })
                        }
                    )
                }
            }
            Text(
                "Number of questions", style =
                    MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15).forEach { n ->
                    FilterChip(
                        selected = state.amount == n,
                        onClick = { viewModel.onAmountSelected(n) },
                        label = { Text("$n") }
                    )
                }
            }

            Button(
                onClick = {
                    val error = viewModel.validateName()
                    if (error == null) {
                        viewModel.startQuiz()
                        onStartQuiz()
                    } else {
                        nameError = error
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Start quiz") }
        }
    }

}
