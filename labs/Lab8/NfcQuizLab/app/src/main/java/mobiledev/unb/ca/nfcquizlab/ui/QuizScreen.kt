package mobiledev.unb.ca.nfcquizlab.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mobiledev.unb.ca.nfcquizlab.R
import mobiledev.unb.ca.nfcquizlab.models.QuestionType
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty
import mobiledev.unb.ca.nfcquizlab.models.TriviaQuestion

@Composable
fun QuizScreen(viewModel: QuizViewModel) {
    val state by viewModel.uiState.collectAsState()

    QuizScreenContent(
        state = state,
        onSelectDifficulty = { difficulty -> viewModel.setDifficulty(difficulty) },
        onWriteTagClick = { category -> viewModel.startWritingTag(category) },
        onCancelOrFinishWriting = { viewModel.cancelOrFinishWritingTag() },
        onClearWriteStatus = { viewModel.clearWriteStatus() },
        onBackClick = { viewModel.clearQuiz() },
        onRefreshClick = { viewModel.loadNewRound() },
        onSelectAnswer = { index, answer -> viewModel.selectAnswer(index, answer) },
        onSubmitQuiz = { viewModel.submitQuiz() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreenContent(
    state: QuizUiState,
    onSelectDifficulty: (QuizDifficulty) -> Unit = {},
    onWriteTagClick: (QuizCategory) -> Unit = {},
    onCancelOrFinishWriting: () -> Unit = {},
    onClearWriteStatus: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onSelectAnswer: (Int, String) -> Unit = { _, _ -> },
    onSubmitQuiz: () -> Unit = {}
) {
    val snackBarHostState = remember { SnackbarHostState() }
    var showCreateTagDialog by rememberSaveable { mutableStateOf(false) }

    if (showCreateTagDialog) {
        CreateTagDialog(
            selectedDifficulty = state.selectedDifficulty,
            onSelectDifficulty = onSelectDifficulty,
            onWriteTagClick = onWriteTagClick,
            onDismiss = { showCreateTagDialog = false }
        )
    }

    LaunchedEffect(state.writeStatusMessage) {
        state.writeStatusMessage?.let { msg ->
            snackBarHostState.showSnackbar(msg)
            onClearWriteStatus()
        }
    }

    LaunchedEffect(state.isNfcReady) {
        // Auto-close the Create Tag dialog if NFC is turned off while backgrounded
        if (!state.isNfcReady) {
            showCreateTagDialog = false
        }
    }

    if (showCreateTagDialog && state.isNfcReady) {
        CreateTagDialog(
            selectedDifficulty = state.selectedDifficulty,
            onSelectDifficulty = onSelectDifficulty,
            onWriteTagClick = onWriteTagClick,
            onDismiss = { showCreateTagDialog = false }
        )
    }

    // Write tag dialog
    state.categoryToWrite?.let { category ->
        AlertDialog(
            onDismissRequest = onCancelOrFinishWriting,
            title = {
                Text(
                    text = if (state.writeSucceeded) "Tag Written!" else "Ready to Write Tag",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val bodyText = when {
                    state.writeSucceeded ->
                        "Successfully wrote ${category.displayName} to the NFC tag.\n\nLift the tag away from your phone and tap Done."

                    state.writeStatusMessage != null ->
                        "${state.writeStatusMessage}\n\nTry holding the tag steady against the back of your phone."

                    else ->
                        "Hold a blank NFC tag against the back of your phone to write.\n\nCategory: ${category.displayName}\nDifficulty Level: ${state.selectedDifficulty}"
                }
                Text(text = bodyText)
            },
            confirmButton = {
                if (state.writeSucceeded) {
                    Button(onClick = onCancelOrFinishWriting) {
                        Text("Done")
                    }
                }
            },
            dismissButton = {
                if (!state.writeSucceeded) {
                    TextButton(onClick = onCancelOrFinishWriting) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.category?.displayName ?: "NFC Trivia",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        val subtitle = if (state.category != null && state.questionSource != null) {
                            "Difficulty: ${state.selectedDifficulty.displayName} • ${state.questionSource.label}"
                        } else {
                            "Difficulty: ${state.selectedDifficulty.displayName}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    if (state.category != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = "Back to Categories"
                            )
                        }
                    }
                },
                actions = {
                    if (state.category != null) {
                        IconButton(onClick = onRefreshClick) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_refresh),
                                contentDescription = "New 3 Questions"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                CircularProgressIndicator()
            }
        } else if (state.questions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NfcStatusBanner(nfcStatus = state.nfcStatus)

                WaitingCategoryScreen(
                    modifier = Modifier.fillMaxSize(),
                    nfcStatus = state.nfcStatus,
                    onOpenCreateTagDialog = { showCreateTagDialog = true }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.isSubmitted) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Score: ${state.score} / ${state.questions.size}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                itemsIndexed(state.questions) { index, question ->
                    QuestionCard(
                        index = index,
                        question = question,
                        selectedAnswer = state.selectedAnswers[index],
                        isSubmitted = state.isSubmitted,
                        onSelectAnswer = { answer -> onSelectAnswer(index, answer) }
                    )
                }

                item {
                    Button(
                        onClick = onSubmitQuiz,
                        enabled = state.selectedAnswers.size == state.questions.size && !state.isSubmitted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit Answers")
                    }
                }
            }
        }
    }
}


@Composable
private fun WaitingCategoryScreen(
    modifier: Modifier = Modifier,
    nfcStatus: NfcStatus = NfcStatus.ENABLED,
    onOpenCreateTagDialog: () -> Unit
) {
    val isNfcReady = nfcStatus == NfcStatus.ENABLED
    val linkColor = MaterialTheme.colorScheme.primary

    val secondaryPrompt = buildAnnotatedString {
        if (isNfcReady) {
            append("Need a tag? ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "create_tag",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = linkColor,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        )
                    ),
                    linkInteractionListener = { onOpenCreateTagDialog() }
                )
            ) {
                append("Create a new tag")
            }
        } else {
            append(
                if (nfcStatus == NfcStatus.UNSUPPORTED) {
                    "NFC hardware is not available on this device."
                } else {
                    "Enable NFC in settings to scan or create tags."
                }
            )
        }
    }

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_nfc_write),
            contentDescription = null,
            tint = if (isNfcReady) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            },
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = when (nfcStatus) {
                NfcStatus.ENABLED -> "Tap an NFC tag to start"
                NfcStatus.DISABLED -> "NFC is turned off"
                NfcStatus.UNSUPPORTED -> "NFC not supported"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = secondaryPrompt,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
fun NfcStatusBanner(nfcStatus: NfcStatus) {
    val context = LocalContext.current

    when (nfcStatus) {
        NfcStatus.UNSUPPORTED -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "This device does not support NFC. Tag reading and writing are disabled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        NfcStatus.DISABLED -> {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "NFC is turned off. Enable it to scan or write tags.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                        }
                    ) {
                        Text("Turn On")
                    }
                }
            }
        }

        NfcStatus.ENABLED -> Unit
    }
}

@Composable
private fun CreateTagDialog(
    selectedDifficulty: QuizDifficulty,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onWriteTagClick: (QuizCategory) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create New Trivia Tag",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Difficulty Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Difficulty",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        QuizDifficulty.entries.forEachIndexed { index, difficulty ->
                            SegmentedButton(
                                selected = selectedDifficulty == difficulty,
                                onClick = { onSelectDifficulty(difficulty) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = QuizDifficulty.entries.size
                                )
                            ) {
                                Text(text = difficulty.displayName)
                            }
                        }
                    }
                }

                // Category Buttons (Each triggers tag writing)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    QuizCategory.entries.forEach { category ->
                        FilledTonalButton(
                            onClick = {
                                onDismiss()
                                onWriteTagClick(category)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun QuestionCard(
    index: Int,
    question: TriviaQuestion,
    selectedAnswer: String?,
    isSubmitted: Boolean,
    onSelectAnswer: (String) -> Unit
) {
    OutlinedCard(
        colors = CardDefaults.outlinedCardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${index + 1}. ${question.question}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (question.type == QuestionType.TRUE_FALSE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    question.allAnswers.forEach { answer ->
                        AnswerButton(
                            answer = answer,
                            isSelected = selectedAnswer == answer,
                            isCorrect = answer == question.correctAnswer,
                            isSubmitted = isSubmitted,
                            onClick = { onSelectAnswer(answer) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                question.allAnswers.forEach { answer ->
                    val isSelected = selectedAnswer == answer
                    val isCorrect = answer == question.correctAnswer

                    val containerColor = when {
                        !isSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                        isSubmitted && isCorrect -> Color(0xFFC8E6C9) // Soft green
                        isSubmitted && isSelected -> Color(0xFFFFCDD2) // Soft red
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    OutlinedButton(
                        onClick = { onSelectAnswer(answer) },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = containerColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = answer, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnswerButton(
    answer: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isSubmitted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        !isSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
        isSubmitted && isCorrect -> Color(0xFFC8E6C9) // Soft green
        isSubmitted && isSelected -> Color(0xFFFFCDD2) // Soft red
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Text(text = answer, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val sampleQuestions = listOf(
    TriviaQuestion(
        category = QuizCategory.SCIENCE_AND_NATURE,
        type = QuestionType.MULTIPLE_CHOICE,
        question = "What planet is closest to the Sun?",
        correctAnswer = "Mercury",
        allAnswers = listOf("Venus", "Mercury", "Mars", "Earth")
    ),
    TriviaQuestion(
        category = QuizCategory.SCIENCE_AND_NATURE,
        type = QuestionType.TRUE_FALSE,
        question = "Sound travels faster in water than in air.",
        correctAnswer = "True",
        allAnswers = listOf("True", "False")
    ),
    TriviaQuestion(
        category = QuizCategory.SCIENCE_AND_NATURE,
        type = QuestionType.MULTIPLE_CHOICE,
        question = "What is the chemical symbol for Gold?",
        correctAnswer = "Au",
        allAnswers = listOf("Ag", "Gd", "Au", "Go")
    )
)

@Preview(showBackground = true, name = "Start Screen")
@Composable
private fun PreviewWaitingScreen() {
    MaterialTheme {
        QuizScreenContent(state = QuizUiState())
    }
}

@Preview(showBackground = true, name = "Active Quiz (In Progress)")
@Composable
private fun PreviewActiveQuiz() {
    MaterialTheme {
        QuizScreenContent(
            state = QuizUiState(
                category = QuizCategory.SCIENCE_AND_NATURE,
                questions = sampleQuestions,
                selectedAnswers = mapOf(0 to "Mercury", 1 to "False"),
                isSubmitted = false
            )
        )
    }
}

@Preview(showBackground = true, name = "Submitted Quiz (Graded)")
@Composable
private fun PreviewSubmittedQuiz() {
    MaterialTheme {
        QuizScreenContent(
            state = QuizUiState(
                category = QuizCategory.SCIENCE_AND_NATURE,
                questions = sampleQuestions,
                selectedAnswers = mapOf(0 to "Mercury", 1 to "False", 2 to "Au"),
                isSubmitted = true
            )
        )
    }
}
