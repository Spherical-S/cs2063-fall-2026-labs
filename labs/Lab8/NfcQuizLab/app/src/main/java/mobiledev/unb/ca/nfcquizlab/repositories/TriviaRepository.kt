package mobiledev.unb.ca.nfcquizlab.repositories

import mobiledev.unb.ca.nfcquizlab.models.QuestionBatchResult
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty

interface TriviaRepository {
    suspend fun getThreeRandomQuestions(
        category: QuizCategory,
        difficulty: QuizDifficulty = QuizDifficulty.EASY
    ): QuestionBatchResult
}
