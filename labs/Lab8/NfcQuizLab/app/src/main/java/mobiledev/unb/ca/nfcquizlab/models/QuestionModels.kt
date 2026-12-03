package mobiledev.unb.ca.nfcquizlab.models

enum class QuestionType(val apiValue: String) {
    MULTIPLE_CHOICE("multiple"),
    TRUE_FALSE("boolean");

    companion object {
        fun fromApiValue(value: String?): QuestionType =
            entries.find { it.apiValue.equals(value, ignoreCase = true) } ?: MULTIPLE_CHOICE
    }
}

enum class QuestionSource(val label: String) {
    LIVE_API("Open Trivia API"),
    OFFLINE("Offline Questions")
}

data class TriviaQuestion(
    val category: QuizCategory,
    val type: QuestionType = QuestionType.MULTIPLE_CHOICE,
    val question: String,
    val correctAnswer: String,
    val allAnswers: List<String> // Shuffled list of correct + incorrect answers
)

data class QuestionBatchResult(
    val questions: List<TriviaQuestion>,
    val source: QuestionSource
)
