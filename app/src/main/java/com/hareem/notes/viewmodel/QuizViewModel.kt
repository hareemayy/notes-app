package com.hareem.notes.viewmodel

import androidx.lifecycle.ViewModel
import com.hareem.notes.quiz.QuizData
import com.hareem.notes.quiz.QuizQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuizState(
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswerIndex: Int? = null,
    val isAnswerChecked: Boolean = false,
    val isQuizComplete: Boolean = false
)

class QuizViewModel : ViewModel() {
    
    private val questions: List<QuizQuestion> = QuizData.questions.shuffled()
    
    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()
    
    fun getCurrentQuestion(): QuizQuestion {
        return questions[_quizState.value.currentQuestionIndex]
    }
    
    fun getTotalQuestions(): Int = questions.size
    
    fun selectAnswer(answerIndex: Int) {
        if (!_quizState.value.isAnswerChecked) {
            _quizState.value = _quizState.value.copy(selectedAnswerIndex = answerIndex)
        }
    }
    
    fun checkAnswer() {
        val state = _quizState.value
        if (state.selectedAnswerIndex != null && !state.isAnswerChecked) {
            val isCorrect = state.selectedAnswerIndex == getCurrentQuestion().correctAnswerIndex
            _quizState.value = state.copy(
                isAnswerChecked = true,
                score = if (isCorrect) state.score + 1 else state.score
            )
        }
    }
    
    fun nextQuestion() {
        val state = _quizState.value
        if (state.currentQuestionIndex < questions.size - 1) {
            _quizState.value = QuizState(
                currentQuestionIndex = state.currentQuestionIndex + 1,
                score = state.score
            )
        } else {
            _quizState.value = state.copy(isQuizComplete = true)
        }
    }
    
    fun resetQuiz() {
        _quizState.value = QuizState()
    }
}
