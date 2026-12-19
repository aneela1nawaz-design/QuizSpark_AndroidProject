package com.example.quizspark.UserInterface.Screens

import androidx.compose.foundation.layout.
*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quizspark.viewmodel.QuizUiState
import com.example.quizspark.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onQuizFinished: () -> Unit,
    onBack: () -> Unit
){
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onQuizFinished()
}
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back")
                    }
                }
            )
        }
    )
    { padding ->
        Box(modifier =
            Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            when {
                state.isLoadingQuestions -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Loading questions...")
                }
                state.questionsError != null -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.questionsError!!, color =
                        MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = viewModel::startQuiz) { Text("Try again") }
                    }

                    state.questions.isEmpty() -> Text(
                    "No questions available. Go back and choose another category.",
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                    )
                    else -> QuestionContent(state, viewModel::selectAnswer,
                    viewModel::nextQuestion)
                }
            }
        }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionContent(
    state: QuizUiState,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
) {
    val question = state.questions[state.currentIndex]
    val answered = state.selectedAnswer != null
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Question ${state.currentIndex + 1} of ${state.questions.size}.Score: ${state.score}",
            style = MaterialTheme.typography.labelLarge
        )
        LinearProgressIndicator(
            progress = { (state.currentIndex + 1f) / state.questions.size },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            question.category, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(question.question, style = MaterialTheme.typography.titleLarge)
        question.answers.forEach { answer ->
            val highlight = when {
                !answered -> null
                answer == question.correctAnswer -> Color(0xFFC8E6C9) // green
                answer == state.selectedAnswer -> Color(0xFFFFCDD2) // red
                else -> null
            }
            val container = highlight ?: MaterialTheme.colorScheme.surfaceVariant
            val content = if (highlight != null) Color.Black else
                MaterialTheme.colorScheme.onSurfaceVariant
            Card(
                onClick = { onAnswer(answer) },
                enabled = !answered,
                colors = CardDefaults.cardColors(
                    containerColor = container, contentColor = content,
                    disabledContainerColor = container, disabledContentColor = content
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(answer, modifier = Modifier.padding(16.dp))
            }
        }
        if (answered) {

            Text(
                if (state.selectedAnswer == question.correctAnswer)
                    "Correct!"
                else "Wrong – the answer is ${question.correctAnswer}",
                style = MaterialTheme.typography.titleMedium

            )

            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (state.currentIndex == state.questions.lastIndex)
                        "See result" else "Next question"
                )
            }
        }
    }
}
