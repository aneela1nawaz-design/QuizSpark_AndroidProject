package com.example.quizspark.UserInterface.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quizspark.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun ResultScreen(
    viewModel: QuizViewModel,
    onPlayAgain: () -> Unit,
    onViewHistory: () -> Unit
){
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val total = state.questions.size
    val percent = if (total > 0) state.score * 100 / total else 0
    LaunchedEffect(state.saveMessage) {

        state.saveMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSaveMessage()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Your result") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier =
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            Text(state.playerName.trim(), style =
                MaterialTheme.typography.headlineSmall)
            Text("${state.score} / $total"
                , style =
                    MaterialTheme.typography.displayMedium)
            Text("$percent% correct"
                , style =
                    MaterialTheme.typography.titleMedium)
            Text(
                when {
                    percent >= 80 -> "Excellent!"
                    percent >= 50 -> "Good job!"
                    else -> "Keep practising!"
                }
            )

            Button(
                onClick = viewModel::saveResult,
                enabled = !state.isSaving && !state.isSaved,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSaving) CircularProgressIndicator(modifier =
                    Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (state.isSaved) "Saved" else "Save result")
            }
            OutlinedButton(onClick = onViewHistory, modifier =
                Modifier.fillMaxWidth()) { Text("View history") }
            TextButton(onClick = onPlayAgain) { Text("Play again") }
           }
        }
    }
