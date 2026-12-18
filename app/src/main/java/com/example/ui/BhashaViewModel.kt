package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BhashaRepository
import com.example.data.CurriculumCatalog
import com.example.data.FirebaseAiRepository
import com.example.model.FluencyCoachResult
import com.example.model.IndianLanguage
import com.example.model.LeaderboardEntry
import com.example.model.LessonProgress
import com.example.model.LessonUnit
import com.example.model.QuizQuestion
import com.example.model.RegionalDialect
import com.example.model.SavedPhrase
import com.example.model.TranslationResult
import com.example.model.UserProfile
import com.example.model.WritingCharacter
import com.example.model.WritingFeedbackResult
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class ActiveQuizSession(
    val lessonId: String?,
    val title: String,
    val language: IndianLanguage,
    val dialect: RegionalDialect,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val builtWords: List<String> = emptyList(),
    val isChecked: Boolean = false,
    val isLastCorrect: Boolean = false,
    val correctCount: Int = 0,
    val heartsRemaining: Int = 3,
    val baseXpReward: Int = 35,
    val isFinished: Boolean = false,
    val isAiGenerated: Boolean = false,
    val earnedXp: Int = 0,
)

private const val TAG = "BhashaVM"
private const val STOP_TIMEOUT_MS = 5000L

class BhashaViewModel(
    private val repository: BhashaRepository,
    private val aiRepository: FirebaseAiRepository,
    private val currentUserId: String,
) : ViewModel() {

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallback, rootError)
        return rootError.message ?: fallback
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreError(error, "Failed to load learner profile")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val lessonProgressState: StateFlow<UiState<List<LessonProgress>>> = repository.observeLessonProgress(currentUserId)
        .map<List<LessonProgress>, UiState<List<LessonProgress>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreError(error, "Failed to load lesson progress")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val savedPhrasesState: StateFlow<UiState<List<SavedPhrase>>> = repository.observeSavedPhrases(currentUserId)
        .map<List<SavedPhrase>, UiState<List<SavedPhrase>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreError(error, "Failed to load saved phrasebook")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(unwrapFirestoreError(error, "Failed to load leaderboard")))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _aiQuizState = MutableStateFlow<AiTaskState<Unit>>(AiTaskState.Idle)
    val aiQuizState: StateFlow<AiTaskState<Unit>> = _aiQuizState.asStateFlow()

    private val _translationState = MutableStateFlow<AiTaskState<TranslationResult>>(AiTaskState.Idle)
    val translationState: StateFlow<AiTaskState<TranslationResult>> = _translationState.asStateFlow()

    private val _writingFeedbackState = MutableStateFlow<AiTaskState<WritingFeedbackResult>>(AiTaskState.Idle)
    val writingFeedbackState: StateFlow<AiTaskState<WritingFeedbackResult>> = _writingFeedbackState.asStateFlow()

    private val _fluencyState = MutableStateFlow<AiTaskState<FluencyCoachResult>>(AiTaskState.Idle)
    val fluencyState: StateFlow<AiTaskState<FluencyCoachResult>> = _fluencyState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun ensureUserInitialized(user: FirebaseUser) {
        viewModelScope.launch {
            val result = repository.ensureUserInitialized(user)
            result.onFailure { e ->
                _snackbarMessage.value = e.localizedMessage ?: "Could not initialize profile."
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectLanguageAndDialect(language: IndianLanguage, dialect: RegionalDialect) {
        viewModelScope.launch {
            repository.updateSelectedLanguage(
                userId = currentUserId,
                languageId = language.id,
                dialectId = dialect.id,
                languageName = language.name
            ).onFailure { e ->
                _snackbarMessage.value = e.localizedMessage ?: "Failed to update language selection."
            }
        }
    }

    fun updateDailyGoal(goalXp: Long) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, goalXp)
                .onSuccess { _snackbarMessage.value = "Daily goal updated to $goalXp XP" }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not update daily goal." }
        }
    }

    fun startUnitQuiz(unit: LessonUnit, language: IndianLanguage, dialect: RegionalDialect) {
        _activeQuiz.value = ActiveQuizSession(
            lessonId = unit.id,
            title = unit.title,
            language = language,
            dialect = dialect,
            questions = unit.questions,
            baseXpReward = unit.xpReward
        )
    }

    fun startAiDialectQuiz(language: IndianLanguage, dialect: RegionalDialect, topic: String) {
        viewModelScope.launch {
            _aiQuizState.value = AiTaskState.Loading
            try {
                val questions = aiRepository.generateDialectQuiz(
                    languageName = language.name,
                    dialectName = dialect.name,
                    topic = topic
                )
                if (questions.isEmpty()) {
                    _aiQuizState.value = AiTaskState.Error("No quiz questions were generated. Please try again.")
                    return@launch
                }
                _aiQuizState.value = AiTaskState.Idle
                _activeQuiz.value = ActiveQuizSession(
                    lessonId = null,
                    title = "${dialect.name}: $topic",
                    language = language,
                    dialect = dialect,
                    questions = questions,
                    baseXpReward = 45,
                    isAiGenerated = true
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI dialect quiz timed out", e)
                _aiQuizState.value = AiTaskState.Error("Quiz generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI dialect quiz failed", e)
                _aiQuizState.value = AiTaskState.Error(e.localizedMessage ?: "Could not generate dialect quiz.")
            }
        }
    }

    fun clearAiQuizError() {
        _aiQuizState.value = AiTaskState.Idle
    }

    fun selectQuizOption(option: String) {
        val current = _activeQuiz.value ?: return
        if (current.isChecked || current.isFinished) return
        _activeQuiz.value = current.copy(selectedOption = option)
    }

    fun toggleBuilderWord(word: String, add: Boolean) {
        val current = _activeQuiz.value ?: return
        if (current.isChecked || current.isFinished) return
        val updated = if (add) current.builtWords + word else {
            val idx = current.builtWords.lastIndexOf(word)
            if (idx >= 0) current.builtWords.toMutableList().apply { removeAt(idx) } else current.builtWords
        }
        _activeQuiz.value = current.copy(builtWords = updated)
    }

    fun checkQuizAnswer() {
        val current = _activeQuiz.value ?: return
        if (current.isChecked || current.isFinished) return
        val q = current.questions.getOrNull(current.currentIndex) ?: return
        val userAnswer = if (q.wordBank.isNotEmpty()) {
            current.builtWords.joinToString(" ").trim()
        } else {
            current.selectedOption?.trim().orEmpty()
        }
        val correct = userAnswer.equals(q.correctAnswer.trim(), ignoreCase = true)
        _activeQuiz.value = current.copy(
            isChecked = true,
            isLastCorrect = correct,
            correctCount = if (correct) current.correctCount + 1 else current.correctCount,
            heartsRemaining = if (correct) current.heartsRemaining else (current.heartsRemaining - 1).coerceAtLeast(0)
        )
    }

    fun advanceQuiz() {
        val current = _activeQuiz.value ?: return
        if (!current.isChecked) return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            val total = current.questions.size.coerceAtLeast(1)
            val scorePercent = ((current.correctCount * 100) / total).coerceIn(0, 100)
            val earnedXp = (current.baseXpReward * (0.5f + 0.5f * (scorePercent / 100f))).toInt().coerceAtLeast(15)
            _activeQuiz.value = current.copy(isFinished = true, earnedXp = earnedXp)

            viewModelScope.launch {
                repository.recordPracticeCompletion(
                    userId = currentUserId,
                    languageId = current.language.id,
                    dialectId = current.dialect.id,
                    languageName = current.language.name,
                    lessonId = current.lessonId,
                    quizScorePercent = scorePercent,
                    xpGain = earnedXp.toLong()
                ).onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Failed to save quiz progress."
                }
            }
        } else {
            _activeQuiz.value = current.copy(
                currentIndex = nextIndex,
                selectedOption = null,
                builtWords = emptyList(),
                isChecked = false,
                isLastCorrect = false
            )
        }
    }

    fun closeQuiz() {
        _activeQuiz.value = null
    }

    fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        targetDialect: String
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            _translationState.value = AiTaskState.Error("Enter a word or sentence to translate.")
            return
        }
        viewModelScope.launch {
            _translationState.value = AiTaskState.Loading
            try {
                val res = aiRepository.translateWithDialect(
                    text = trimmed,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                    targetDialect = targetDialect
                )
                _translationState.value = AiTaskState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                _translationState.value = AiTaskState.Error("Translation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                _translationState.value = AiTaskState.Error(e.localizedMessage ?: "Translation failed.")
            }
        }
    }

    fun saveTranslationToPhrasebook(result: TranslationResult) {
        viewModelScope.launch {
            val phrase = SavedPhrase(
                sourceText = result.sourceText,
                sourceLanguage = result.sourceLanguage,
                targetLanguage = result.targetLanguage,
                dialect = result.dialect,
                translatedText = result.translatedText,
                transliteration = result.transliteration,
                pronunciationTip = result.pronunciationTip,
                culturalNote = result.culturalNote
            )
            repository.savePhrase(currentUserId, phrase)
                .onSuccess { _snackbarMessage.value = "Saved to your dialect phrasebook!" }
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not save phrase." }
        }
    }

    fun deleteSavedPhrase(phraseId: String) {
        viewModelScope.launch {
            repository.deleteSavedPhrase(currentUserId, phraseId)
                .onFailure { e -> _snackbarMessage.value = e.localizedMessage ?: "Could not remove phrase." }
        }
    }

    fun evaluateHandwriting(
        bitmap: Bitmap,
        character: WritingCharacter,
        language: IndianLanguage,
        dialect: RegionalDialect
    ) {
        viewModelScope.launch {
            _writingFeedbackState.value = AiTaskState.Loading
            try {
                val feedback = aiRepository.evaluateHandwriting(
                    drawnBitmap = bitmap,
                    targetCharacter = character.character,
                    scriptName = language.scriptName,
                    languageName = language.name,
                    pronunciation = character.transliteration
                )
                _writingFeedbackState.value = AiTaskState.Success(feedback)
                if (feedback.isGoodMatch || feedback.accuracyScore >= 60) {
                    repository.recordPracticeCompletion(
                        userId = currentUserId,
                        languageId = language.id,
                        dialectId = dialect.id,
                        languageName = language.name,
                        lessonId = null,
                        quizScorePercent = feedback.accuracyScore,
                        xpGain = 15L
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Writing evaluation timed out", e)
                _writingFeedbackState.value = AiTaskState.Error("Evaluation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Writing evaluation failed", e)
                _writingFeedbackState.value = AiTaskState.Error(e.localizedMessage ?: "Could not evaluate handwriting.")
            }
        }
    }

    fun resetWritingFeedback() {
        _writingFeedbackState.value = AiTaskState.Idle
    }

    fun practiceFluency(
        language: IndianLanguage,
        dialect: RegionalDialect,
        userAttempt: String,
        scenario: String
    ) {
        val trimmed = userAttempt.trim()
        if (trimmed.isEmpty()) {
            _fluencyState.value = AiTaskState.Error("Type what you want to say in ${dialect.name}.")
            return
        }
        viewModelScope.launch {
            _fluencyState.value = AiTaskState.Loading
            try {
                val res = aiRepository.coachConversation(
                    languageName = language.name,
                    dialectName = dialect.name,
                    userAttempt = trimmed,
                    scenario = scenario
                )
                _fluencyState.value = AiTaskState.Success(res)
                repository.recordPracticeCompletion(
                    userId = currentUserId,
                    languageId = language.id,
                    dialectId = dialect.id,
                    languageName = language.name,
                    lessonId = null,
                    quizScorePercent = null,
                    xpGain = 10L
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Fluency coach timed out", e)
                _fluencyState.value = AiTaskState.Error("Fluency coach timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fluency coach failed", e)
                _fluencyState.value = AiTaskState.Error(e.localizedMessage ?: "Fluency coach failed.")
            }
        }
    }
}
