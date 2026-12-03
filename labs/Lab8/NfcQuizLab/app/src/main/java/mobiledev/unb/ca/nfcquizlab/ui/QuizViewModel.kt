package mobiledev.unb.ca.nfcquizlab.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mobiledev.unb.ca.nfcquizlab.models.QuestionSource
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty
import mobiledev.unb.ca.nfcquizlab.models.TriviaQuestion
import mobiledev.unb.ca.nfcquizlab.repositories.LocalTriviaRepository
import mobiledev.unb.ca.nfcquizlab.repositories.OpenTriviaApiRepository
import mobiledev.unb.ca.nfcquizlab.repositories.TriviaRepository

enum class NfcStatus {
    UNSUPPORTED,
    DISABLED,
    ENABLED
}

data class QuizUiState(
    val nfcStatus: NfcStatus = NfcStatus.UNSUPPORTED,
    val category: QuizCategory? = null,
    val selectedDifficulty: QuizDifficulty = QuizDifficulty.EASY,
    val isFromTag: Boolean = false,
    val isLoading: Boolean = false,
    val questionSource: QuestionSource? = null,
    val questions: List<TriviaQuestion> = emptyList(),
    val selectedAnswers: Map<Int, String> = emptyMap(),
    val isSubmitted: Boolean = false,
    val categoryToWrite: QuizCategory? = null, // Non-null when waiting to write a tag
    val writeSucceeded: Boolean = false,
    val writeStatusMessage: String? = null
) {
    val score: Int
        get() = questions.mapIndexed { index, q ->
            if (selectedAnswers[index] == q.correctAnswer) 1 else 0
        }.sum()

    val isNfcReady: Boolean
        get() = nfcStatus == NfcStatus.ENABLED
}

class QuizViewModel(
    private val localRepository: TriviaRepository = LocalTriviaRepository(),
    private val apiRepository: TriviaRepository = OpenTriviaApiRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun updateNfcStatus(status: NfcStatus) {
        _uiState.update { current ->
            // Cancel any pending write prompt if NFC was turned off while backgrounded
            val shouldCancelWrite = status != NfcStatus.ENABLED && current.categoryToWrite != null
            current.copy(
                nfcStatus = status,
                categoryToWrite = if (shouldCancelWrite) null else current.categoryToWrite,
                writeSucceeded = if (shouldCancelWrite) false else current.writeSucceeded,
                writeStatusMessage = if (shouldCancelWrite) null else current.writeStatusMessage
            )
        }
    }

    fun loadCategory(
        categoryId: Int?,
        isFromTag: Boolean = false,
        difficulty: QuizDifficulty = _uiState.value.selectedDifficulty
    ) {
        val category = QuizCategory.fromId(categoryId)
        val activeRepo = if (isFromTag) apiRepository else localRepository
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    category = category,
                    selectedDifficulty = difficulty,
                    isFromTag = isFromTag,
                    isLoading = true,
                    questions = emptyList(),
                    selectedAnswers = emptyMap(),
                    isSubmitted = false
                )
            }

            val batchResult = activeRepo.getThreeRandomQuestions(
                category = category,
                difficulty = difficulty
            )

            _uiState.update {
                it.copy(
                    isLoading = false,
                    questions = batchResult.questions,
                    questionSource = batchResult.source
                )
            }
        }
    }

    fun selectAnswer(questionIndex: Int, answer: String) {
        if (_uiState.value.isSubmitted) {
            return
        }

        _uiState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionIndex to answer))
        }
    }

    fun loadNewRound() {
        val current = _uiState.value
        val currentCategory = current.category ?: return
        loadCategory(
            categoryId = currentCategory.id,
            isFromTag = current.isFromTag,
            difficulty = current.selectedDifficulty
        )
    }

    fun setDifficulty(difficulty: QuizDifficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun submitQuiz() {
        _uiState.update { it.copy(isSubmitted = true) }
    }

    fun clearQuiz() {
        // Preserve both selectedDifficulty and nfcStatus when returning to the category screen
        _uiState.update {
            QuizUiState(
                nfcStatus = it.nfcStatus,
                selectedDifficulty = it.selectedDifficulty
            )
        }
    }

    fun startWritingTag(category: QuizCategory) {
        if (!_uiState.value.isNfcReady) {
            return
        }

        _uiState.update {
            it.copy(
                categoryToWrite = category,
                writeSucceeded = false,
                writeStatusMessage = null
            )
        }
    }

    fun onTagWriteCompleted(success: Boolean, message: String) {
        _uiState.update {
            it.copy(
                writeSucceeded = success,
                writeStatusMessage = message
            )
        }
    }

    fun cancelOrFinishWritingTag() {
        _uiState.update {
            it.copy(
                categoryToWrite = null,
                writeSucceeded = false,
                writeStatusMessage = null
            )
        }
    }

    fun clearWriteStatus() {
        _uiState.update { it.copy(writeStatusMessage = null) }
    }
}
