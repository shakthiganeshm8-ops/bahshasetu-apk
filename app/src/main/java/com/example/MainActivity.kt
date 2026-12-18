package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.BhashaRepository
import com.example.data.FirebaseAiRepository
import com.example.data.SpeechHelper
import com.example.firebase.configureAppCheck
import com.example.model.UserProfile
import com.example.ui.BhashaViewModel
import com.example.ui.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.QuizOverlayScreen
import com.example.ui.screens.TranslateScreen
import com.example.ui.screens.WriteScreen
import android.content.Context
import com.example.ui.theme.BhashaSetuTheme
import com.example.ui.theme.IndianThemeStyle
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class BhashaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    LEARN(R.string.tab_learn, Icons.Filled.School, Icons.Outlined.School, "nav_learn"),
    WRITE(R.string.tab_write, Icons.Filled.Draw, Icons.Outlined.Draw, "nav_write"),
    TRANSLATE(R.string.tab_translate, Icons.Filled.Translate, Icons.Outlined.Translate, "nav_translate"),
    LEAGUES(R.string.tab_leagues, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_leagues")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or creating ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val prefs = remember { getSharedPreferences("bhasha_prefs", Context.MODE_PRIVATE) }
            var themeStyle by remember {
                val savedName = prefs.getString("indian_theme_style", IndianThemeStyle.SAFFRON_PEACOCK.name)
                mutableStateOf(
                    IndianThemeStyle.entries.firstOrNull { it.name == savedName }
                        ?: IndianThemeStyle.SAFFRON_PEACOCK
                )
            }
            BhashaSetuTheme(themeStyle = themeStyle) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent(
                        currentThemeStyle = themeStyle,
                        onSelectThemeStyle = { nextStyle ->
                            themeStyle = nextStyle
                            prefs.edit().putString("indian_theme_style", nextStyle.name).apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppContent(
    currentThemeStyle: IndianThemeStyle,
    onSelectThemeStyle: (IndianThemeStyle) -> Unit,
    auth: FirebaseAuth = Firebase.auth
) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedBhashaApp(
                currentUser = user,
                currentThemeStyle = currentThemeStyle,
                onSelectThemeStyle = onSelectThemeStyle
            )
        }
    }
}

@Composable
private fun AuthenticatedBhashaApp(
    currentUser: FirebaseUser,
    currentThemeStyle: IndianThemeStyle,
    onSelectThemeStyle: (IndianThemeStyle) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val speechHelper = remember(context) { SpeechHelper(context) }
    DisposableEffect(speechHelper) {
        onDispose { speechHelper.release() }
    }

    val viewModel: BhashaViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                BhashaViewModel(
                    repository = BhashaRepository(db),
                    aiRepository = FirebaseAiRepository(),
                    currentUserId = currentUser.uid
                )
            }
        }
    )

    LaunchedEffect(currentUser.uid) {
        viewModel.ensureUserInitialized(currentUser)
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val savedPhrasesState by viewModel.savedPhrasesState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val aiQuizState by viewModel.aiQuizState.collectAsStateWithLifecycle()
    val translationState by viewModel.translationState.collectAsStateWithLifecycle()
    val writingFeedbackState by viewModel.writingFeedbackState.collectAsStateWithLifecycle()
    val fluencyState by viewModel.fluencyState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    var activeTab by rememberSaveable { mutableStateOf(BhashaTab.LEARN) }

    if (activeTab != BhashaTab.LEARN && activeQuiz == null) {
        BackHandler { activeTab = BhashaTab.LEARN }
    }

    val quizSession = activeQuiz
    if (quizSession != null) {
        QuizOverlayScreen(
            session = quizSession,
            onSelectOption = viewModel::selectQuizOption,
            onToggleBuilderWord = viewModel::toggleBuilderWord,
            onCheckAnswer = viewModel::checkQuizAnswer,
            onAdvance = viewModel::advanceQuiz,
            onClose = viewModel::closeQuiz,
            onSpeakPhrase = speechHelper::speak
        )
        return
    }

    val resolvedProfile = when (val state = profileState) {
        is UiState.Success -> state.data ?: UserProfile(
            userId = currentUser.uid,
            displayName = currentUser.displayName ?: "Learner"
        )
        else -> null
    }

    val lessonProgress = (lessonProgressState as? UiState.Success)?.data ?: emptyList()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        BhashaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        BhashaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when {
                        profileState is UiState.Loading -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                        profileState is UiState.Error -> {
                            val err = (profileState as UiState.Error).message
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = err,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        resolvedProfile != null -> {
                            when (activeTab) {
                                BhashaTab.LEARN -> LearnScreen(
                                    profile = resolvedProfile,
                                    lessonProgress = lessonProgress,
                                    aiQuizState = aiQuizState,
                                    currentThemeStyle = currentThemeStyle,
                                    onSelectThemeStyle = onSelectThemeStyle,
                                    onSelectLanguageAndDialect = viewModel::selectLanguageAndDialect,
                                    onStartUnitQuiz = viewModel::startUnitQuiz,
                                    onStartAiDialectQuiz = viewModel::startAiDialectQuiz,
                                    onClearAiQuizError = viewModel::clearAiQuizError,
                                    onSpeakPhrase = speechHelper::speak,
                                    onUpdateDailyGoal = viewModel::updateDailyGoal,
                                    onSignOut = {
                                        signOut(credentialManager = credentialManager, scope = scope)
                                    }
                                )
                                BhashaTab.WRITE -> WriteScreen(
                                    profile = resolvedProfile,
                                    feedbackState = writingFeedbackState,
                                    onEvaluateHandwriting = viewModel::evaluateHandwriting,
                                    onResetFeedback = viewModel::resetWritingFeedback,
                                    onSpeakPhrase = speechHelper::speak
                                )
                                BhashaTab.TRANSLATE -> TranslateScreen(
                                    profile = resolvedProfile,
                                    translationState = translationState,
                                    fluencyState = fluencyState,
                                    savedPhrasesState = savedPhrasesState,
                                    onTranslate = viewModel::translate,
                                    onSavePhrase = viewModel::saveTranslationToPhrasebook,
                                    onDeletePhrase = viewModel::deleteSavedPhrase,
                                    onPracticeFluency = viewModel::practiceFluency,
                                    onSpeakPhrase = speechHelper::speak
                                )
                                BhashaTab.LEAGUES -> LeaderboardScreen(
                                    profile = resolvedProfile,
                                    currentUserId = currentUser.uid,
                                    leaderboardState = leaderboardState
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
