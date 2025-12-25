package com.hareem.notes.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hareem.notes.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onBack: () -> Unit,
    viewModel: QuizViewModel = viewModel()
) {
    val quizState by viewModel.quizState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Time") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (quizState.isQuizComplete) {
                QuizResultScreen(
                    score = quizState.score,
                    totalQuestions = viewModel.getTotalQuestions(),
                    onRetry = { viewModel.resetQuiz() },
                    onBack = onBack
                )
            } else {
                QuizQuestionScreen(
                    viewModel = viewModel,
                    quizState = quizState
                )
            }
        }
    }
}

@Composable
fun QuizQuestionScreen(
    viewModel: QuizViewModel,
    quizState: com.hareem.notes.viewmodel.QuizState
) {
    val currentQuestion = viewModel.getCurrentQuestion()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress indicator
        LinearProgressIndicator(
            progress = { (quizState.currentQuestionIndex + 1).toFloat() / viewModel.getTotalQuestions() },
            modifier = Modifier.fillMaxWidth()
        )
        
        Text(
            text = "Question ${quizState.currentQuestionIndex + 1} of ${viewModel.getTotalQuestions()}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Text(
                text = currentQuestion.question,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Options
        currentQuestion.options.forEachIndexed { index, option ->
            OptionButton(
                text = option,
                isSelected = quizState.selectedAnswerIndex == index,
                isCorrect = index == currentQuestion.correctAnswerIndex,
                showResult = quizState.isAnswerChecked,
                onClick = { viewModel.selectAnswer(index) }
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Action button
        Button(
            onClick = {
                if (quizState.isAnswerChecked) {
                    viewModel.nextQuestion()
                } else {
                    viewModel.checkAnswer()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = quizState.selectedAnswerIndex != null
        ) {
            Text(
                if (quizState.isAnswerChecked) {
                    if (quizState.currentQuestionIndex < viewModel.getTotalQuestions() - 1) "Next" else "Finish"
                } else {
                    "Check Answer"
                }
            )
        }
    }
}

@Composable
fun OptionButton(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    showResult: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        !showResult && isSelected -> MaterialTheme.colorScheme.primaryContainer
        showResult && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
        showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }
    
    val borderColor = when {
        !showResult && isSelected -> MaterialTheme.colorScheme.primary
        showResult && isCorrect -> MaterialTheme.colorScheme.tertiary
        showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outline
    }
    
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = backgroundColor
        ),
        border = BorderStroke(2.dp, borderColor),
        enabled = !showResult
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(8.dp),
            textAlign = TextAlign.Start
        )
    }
}

@Composable
fun QuizResultScreen(
    score: Int,
    totalQuestions: Int,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quiz Complete!",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Your Score",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$score / $totalQuestions",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${(score * 100 / totalQuestions)}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Try Again")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Notes")
        }
    }
}
