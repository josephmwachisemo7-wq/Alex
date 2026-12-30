package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.AlexAiScreen
import com.example.ui.AlexViewModel
import com.example.ui.AuthWelcomeScreen
import com.example.ui.ComplimentsScreen
import com.example.ui.HomeScreen
import com.example.ui.LearnScreen
import com.example.ui.MainTab
import com.example.ui.QuotesScreen
import com.example.ui.SettingsScreen
import com.example.ui.theme.AlexTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AlexAppRoot()
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val AlexDestinations = listOf(
    NavDestination(MainTab.HOME, R.string.tab_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MainTab.ALEX_AI, R.string.tab_alex, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(MainTab.COMPLIMENTS, R.string.tab_compliments, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    NavDestination(MainTab.QUOTES, R.string.tab_quotes, Icons.Rounded.FormatQuote, Icons.Outlined.FormatQuote),
    NavDestination(MainTab.LEARN, R.string.tab_learn, Icons.Rounded.School, Icons.Outlined.School)
)

@Composable
private fun AlexAppRoot() {
    val viewModel: AlexViewModel = viewModel()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()

    var currentUser by remember {
        mutableStateOf(
            try {
                Firebase.auth.currentUser
            } catch (_: Exception) {
                null
            }
        )
    }

    DisposableEffect(Unit) {
        val auth = try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth?.addAuthStateListener(listener)
        onDispose {
            auth?.removeAuthStateListener(listener)
        }
    }

    // Trigger cloud sync automatically when a Google user signs in
    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            viewModel.syncCloudNow()
        }
    }

    AlexTheme(darkTheme = preferences.darkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val showMainApp = currentUser != null || preferences.offlineModeEntered
            if (!showMainApp) {
                AuthWelcomeScreen(
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    },
                    onContinueOffline = {
                        viewModel.setOfflineModeEntered(true)
                    }
                )
            } else {
                // Scope authenticated sessions cleanly by UID (or "offline_local" when local-only)
                key(currentUser?.uid ?: "offline_local") {
                    AlexMainShell(
                        viewModel = viewModel,
                        currentUser = currentUser,
                        onAuthChanged = {
                            currentUser = Firebase.auth.currentUser
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AlexMainShell(
    viewModel: AlexViewModel,
    currentUser: com.google.firebase.auth.FirebaseUser?,
    onAuthChanged: () -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val alexSubTab by viewModel.alexSubTab.collectAsStateWithLifecycle()
    val learnSubTab by viewModel.learnSubTab.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val isDeviceOnline by viewModel.isDeviceOnline.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val quotes by viewModel.quotes.collectAsStateWithLifecycle()
    val compliments by viewModel.compliments.collectAsStateWithLifecycle()
    val tips by viewModel.tips.collectAsStateWithLifecycle()
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val selectedStyle by viewModel.selectedStyle.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val starterState by viewModel.starterState.collectAsStateWithLifecycle()
    val replyState by viewModel.replyState.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val currentStarter by viewModel.currentStarter.collectAsStateWithLifecycle()
    val remoteSettings by viewModel.remoteSettings.collectAsStateWithLifecycle()
    val selectedCompCat by viewModel.selectedComplimentCategory.collectAsStateWithLifecycle()
    val compGirlName by viewModel.complimentGirlName.collectAsStateWithLifecycle()
    val activeCompliment by viewModel.activeCompliment.collectAsStateWithLifecycle()
    val generatedCompText by viewModel.generatedComplimentText.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val isOnlineAiActive = isDeviceOnline && preferences.useOnlineAi
    val dailySnapshot = remember(quotes, compliments) {
        viewModel.buildDailySnapshot(quotes, compliments)
    }
    val favQuoteCount = remember(quotes) { quotes.count { it.isFavourite } }
    val favCompCount = remember(compliments) { compliments.count { it.isFavourite } }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val effectiveUserName = preferences.userName.ifBlank {
        currentUser?.displayName?.substringBefore(" ").orEmpty()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !showSettings) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 4.dp
                    ) {
                        AlexDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.route}")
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
                if (useNavRail && !showSettings) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AlexDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (showSettings) {
                        SettingsScreen(
                            currentUser = currentUser,
                            preferences = preferences,
                            isSyncing = isSyncing,
                            syncMessage = syncMessage,
                            favQuoteCount = favQuoteCount,
                            favComplimentCount = favCompCount,
                            chatCount = chatHistory.size,
                            onBack = { viewModel.setShowSettings(false) },
                            onAuthChanged = onAuthChanged,
                            onSaveUserName = viewModel::setUserName,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onToggleDailyNotifications = viewModel::setDailyNotifications,
                            onToggleOnlineAi = viewModel::setUseOnlineAi,
                            onSelectDefaultStyle = viewModel::selectStyle,
                            onSyncNow = viewModel::syncCloudNow,
                            onClearHistory = viewModel::clearHistory
                        )
                    } else {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    userName = effectiveUserName,
                                    isOnlineAiActive = isOnlineAiActive,
                                    dailySnapshot = dailySnapshot,
                                    conversationStarter = currentStarter,
                                    challengeCompleted = preferences.completedChallengeDates.contains(viewModel.todayDateKey),
                                    remoteSettings = remoteSettings,
                                    favouriteCount = favQuoteCount + favCompCount,
                                    onTalkToAlex = { viewModel.openAlexChat() },
                                    onOpenStarterAssistant = viewModel::openStarterAssistant,
                                    onOpenReplyAssistant = viewModel::openReplyAssistant,
                                    onOpenPractice = viewModel::openPractice,
                                    onOpenQuotes = { viewModel.selectTab(MainTab.QUOTES) },
                                    onOpenCompliments = { viewModel.selectTab(MainTab.COMPLIMENTS) },
                                    onOpenSettings = { viewModel.setShowSettings(true) },
                                    onShuffleStarter = viewModel::shuffleStarter,
                                    onToggleChallenge = viewModel::toggleChallengeDone,
                                    onCopied = viewModel::notifyCopied
                                )
                                MainTab.ALEX_AI -> AlexAiScreen(
                                    subTab = alexSubTab,
                                    onSelectSubTab = viewModel::setAlexSubTab,
                                    isOnlineAiActive = isOnlineAiActive,
                                    selectedStyle = selectedStyle,
                                    onSelectStyle = viewModel::selectStyle,
                                    chatHistory = chatHistory,
                                    streamState = aiStreamState,
                                    onSendCoachMessage = viewModel::sendCoachMessage,
                                    onUseOfflinePrompt = viewModel::useOfflineForFailedPrompt,
                                    onDismissError = viewModel::dismissAiError,
                                    starterState = starterState,
                                    onSelectStarterSetting = viewModel::selectStarterSetting,
                                    onUpdateStarterDetail = viewModel::updateStarterDetail,
                                    onUpdateStarterQuestion = viewModel::updateStarterQuestion,
                                    onGenerateOpeners = viewModel::generateStarterOpeners,
                                    onAskStarterQuestion = viewModel::askStarterQuestion,
                                    replyState = replyState,
                                    onUpdateReplyInput = viewModel::updateReplyInput,
                                    onAnalyzeReply = viewModel::analyzeReply,
                                    onCopied = viewModel::notifyCopied
                                )
                                MainTab.COMPLIMENTS -> ComplimentsScreen(
                                    selectedCategory = selectedCompCat,
                                    girlName = compGirlName,
                                    activeCompliment = activeCompliment,
                                    generatedCustomText = generatedCompText,
                                    allCompliments = compliments,
                                    onSelectCategory = viewModel::selectComplimentCategory,
                                    onUpdateGirlName = viewModel::updateComplimentGirlName,
                                    onGenerateAnother = viewModel::generateNextCompliment,
                                    onToggleCurrentFavourite = viewModel::toggleCurrentComplimentFavourite,
                                    onToggleFavourite = viewModel::toggleComplimentFavourite,
                                    onCopied = viewModel::notifyCopied
                                )
                                MainTab.QUOTES -> QuotesScreen(
                                    quotes = quotes,
                                    onToggleFavourite = viewModel::toggleQuoteFavourite,
                                    onCopied = viewModel::notifyCopied
                                )
                                MainTab.LEARN -> LearnScreen(
                                    subTab = learnSubTab,
                                    onSelectSubTab = viewModel::setLearnSubTab,
                                    tips = tips,
                                    isOnlineAiActive = isOnlineAiActive,
                                    practiceState = practiceState,
                                    onStartScenario = viewModel::startPracticeScenario,
                                    onExitScenario = viewModel::exitPracticeScenario,
                                    onSendPracticeReply = viewModel::sendPracticeReply,
                                    onRetryPracticeOffline = viewModel::applyOfflinePracticeFallback,
                                    onCopied = viewModel::notifyCopied
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
