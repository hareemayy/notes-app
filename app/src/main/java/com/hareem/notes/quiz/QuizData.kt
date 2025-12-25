package com.hareem.notes.quiz

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)

object QuizData {
    val questions = listOf(
        QuizQuestion(
            question = "What is the capital of France?",
            options = listOf("London", "Berlin", "Paris", "Madrid"),
            correctAnswerIndex = 2
        ),
        QuizQuestion(
            question = "Which programming language is used for Android development?",
            options = listOf("Python", "Kotlin", "Ruby", "Swift"),
            correctAnswerIndex = 1
        ),
        QuizQuestion(
            question = "What does CPU stand for?",
            options = listOf("Central Processing Unit", "Computer Personal Unit", "Central Processor Utility", "Central Performance Unit"),
            correctAnswerIndex = 0
        ),
        QuizQuestion(
            question = "Which planet is known as the Red Planet?",
            options = listOf("Venus", "Jupiter", "Mars", "Saturn"),
            correctAnswerIndex = 2
        ),
        QuizQuestion(
            question = "What is the largest ocean on Earth?",
            options = listOf("Atlantic Ocean", "Indian Ocean", "Arctic Ocean", "Pacific Ocean"),
            correctAnswerIndex = 3
        ),
        QuizQuestion(
            question = "Who painted the Mona Lisa?",
            options = listOf("Vincent van Gogh", "Pablo Picasso", "Leonardo da Vinci", "Michelangelo"),
            correctAnswerIndex = 2
        ),
        QuizQuestion(
            question = "What is the smallest prime number?",
            options = listOf("0", "1", "2", "3"),
            correctAnswerIndex = 2
        ),
        QuizQuestion(
            question = "Which year did World War II end?",
            options = listOf("1943", "1944", "1945", "1946"),
            correctAnswerIndex = 2
        )
    )
}
