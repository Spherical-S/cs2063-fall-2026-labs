package mobiledev.unb.ca.nfcquizlab.repositories

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import mobiledev.unb.ca.nfcquizlab.models.QuestionBatchResult
import mobiledev.unb.ca.nfcquizlab.models.QuestionSource
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty
import mobiledev.unb.ca.nfcquizlab.models.QuestionType
import mobiledev.unb.ca.nfcquizlab.models.TriviaQuestion
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Serializable
private data class OpenTriviaResponse(
    @SerialName("response_code") val responseCode: Int,
    @SerialName("results") val results: List<OpenTriviaQuestionDto> = emptyList()
)

@Serializable
private data class OpenTriviaQuestionDto(
    @SerialName("type") val type: String,
    @SerialName("difficulty") val difficulty: String,
    @SerialName("category") val category: String,
    @SerialName("question") val question: String,
    @SerialName("correct_answer") val correctAnswer: String,
    @SerialName("incorrect_answers") val incorrectAnswers: List<String>
)

/**
 * Trivia Repository which uses Open Trivia DB (https://opentdb.com/api_config.php)
 * to populate the questions
 */
class OpenTriviaApiRepository(
    private val client: OkHttpClient = OkHttpClient(),
    private val fallbackRepository: TriviaRepository = LocalTriviaRepository()
) : TriviaRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getThreeRandomQuestions(
        category: QuizCategory,
        difficulty: QuizDifficulty
    ): QuestionBatchResult = withContext(Dispatchers.IO) {
        val url = "https://opentdb.com/api.php" +
                "?amount=3" +
                "&category=${category.id}" +
                "&difficulty=${difficulty.apiValue}" +
                "&encode=url3986"

        val request = Request.Builder().url(url).build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    return@withContext fallbackRepository.getThreeRandomQuestions(category, difficulty)
                }

                val parsed = json.decodeFromString<OpenTriviaResponse>(body)
                if (parsed.responseCode != 0 || parsed.results.isEmpty()) {
                    return@withContext fallbackRepository.getThreeRandomQuestions(category, difficulty)
                }

                val questions = parsed.results.map { dto ->
                    val type = QuestionType.fromApiValue(dto.type.decodeUrl3986())
                    val decodedQuestion = dto.question.decodeUrl3986()
                    val decodedCorrect = dto.correctAnswer.decodeUrl3986()
                    val decodedIncorrect = dto.incorrectAnswers.map { it.decodeUrl3986() }

                    val orderedAnswers = if (type == QuestionType.TRUE_FALSE) {
                        listOf("True", "False")
                    } else {
                        (decodedIncorrect + decodedCorrect).shuffled()
                    }

                    TriviaQuestion(
                        category = category,
                        type = type,
                        question = decodedQuestion,
                        correctAnswer = decodedCorrect,
                        allAnswers = orderedAnswers
                    )
                }

                QuestionBatchResult(
                    questions = questions,
                    source = QuestionSource.LIVE_API
                )
            }
        } catch (_: Exception) {
            fallbackRepository.getThreeRandomQuestions(category, difficulty)
        }
    }

    private fun String.decodeUrl3986(): String =
        URLDecoder.decode(this, StandardCharsets.UTF_8.name())
}
