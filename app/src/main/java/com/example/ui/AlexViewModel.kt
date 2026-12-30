package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.OfflineAlexEngine
import com.example.ai.OnlineAlexAiService
import com.example.ai.PracticeTurnFeedback
import com.example.ai.ReplyAnalysisResult
import com.example.ai.StarterOpenerResult
import com.example.data.AlexRepository
import com.example.data.local.AlexDatabase
import com.example.data.local.ChatHistoryEntity
import com.example.data.local.ComplimentEntity
import com.example.data.local.ConversationTipEntity
import com.example.data.local.QuoteEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesStore
import com.example.data.remote.AlexCloudRepository
import com.example.data.remote.RemoteAppSettings
import com.example.data.remote.RemoteDailyContent
import com.example.data.seed.PracticeScenario
import com.example.data.seed.PreloadedCoachingData
import com.example.data.seed.PreloadedCompliments
import com.example.network.NetworkObserver
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MainTab(val route: String) {
    HOME("home"),
    ALEX_AI("alex_ai"),
    COMPLIMENTS("compliments"),
    QUOTES("quotes"),
    LEARN("learn")
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val userMessage: String, val partialReply: String, val style: String) : AiStreamState
    data class Error(val userMessage: String, val style: String, val message: String) : AiStreamState
}

data class ReplyAssistantState(
    val inputMessage: String = "",
    val selectedStyle: String = "Romantic",
    val isLoading: Boolean = false,
    val result: ReplyAnalysisResult? = null,
    val error: String? = null
)

data class PracticeBubble(
    val isUser: Boolean,
    val text: String,
    val score: Int? = null,
    val feedback: String? = null,
    val alternative: String? = null,
    val fromOnlineAi: Boolean = false
)

data class PracticeState(
    val activeScenario: PracticeScenario? = null,
    val messages: List<PracticeBubble> = emptyList(),
    val isEvaluating: Boolean = false,
    val error: String? = null,
    val latestScore: Int? = null
)

data class StarterAssistantState(
    val selectedSetting: String = "Coffee Shop",
    val detailInput: String = "",
    val questionInput: String = "",
    val isAnsweringQuestion: Boolean = false,
    val questionAnswer: String = "",
    val answerFromOnlineAi: Boolean = false,
    val questionError: String? = null,
    val isGeneratingOpeners: Boolean = false,
    val openersResult: StarterOpenerResult? = null,
    val openersError: String? = null
)

data class DailySnapshot(
    val dateKey: String,
    val quoteText: String,
    val quoteAuthor: String,
    val complimentText: String,
    val confidenceTip: String,
    val challenge: String
)

class AlexViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AlexDatabase.getInstance(application)
    private val prefsStore = UserPreferencesStore(application)
    private val cloudRepo = AlexCloudRepository(application)
    private val repository = AlexRepository(db.alexDao(), prefsStore, cloudRepo)
    private val onlineAi = OnlineAlexAiService()
    private val networkObserver = NetworkObserver(application)

    val isDeviceOnline: StateFlow<Boolean> = networkObserver.isOnline

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val quotes: StateFlow<List<QuoteEntity>> = repository.quotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val compliments: StateFlow<List<ComplimentEntity>> = repository.compliments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tips: StateFlow<List<ConversationTipEntity>> = repository.conversationTips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreloadedCoachingData.tips)

    val chatHistory: StateFlow<List<ChatHistoryEntity>> = repository.chatHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _alexSubTab = MutableStateFlow(0) // 0 = Coach Chat, 1 = What Should I Reply?
    val alexSubTab: StateFlow<Int> = _alexSubTab.asStateFlow()

    private val _learnSubTab = MutableStateFlow(0) // 0 = Guides, 1 = Practice
    val learnSubTab: StateFlow<Int> = _learnSubTab.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _selectedStyle = MutableStateFlow("Confident")
    val selectedStyle: StateFlow<String> = _selectedStyle.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _replyState = MutableStateFlow(ReplyAssistantState())
    val replyState: StateFlow<ReplyAssistantState> = _replyState.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeState())
    val practiceState: StateFlow<PracticeState> = _practiceState.asStateFlow()

    private val _starterState = MutableStateFlow(StarterAssistantState())
    val starterState: StateFlow<StarterAssistantState> = _starterState.asStateFlow()

    private val _remoteDaily = MutableStateFlow<RemoteDailyContent?>(null)
    private val _remoteSettings = MutableStateFlow<RemoteAppSettings?>(null)
    val remoteSettings: StateFlow<RemoteAppSettings?> = _remoteSettings.asStateFlow()

    private val _starterIndex = MutableStateFlow(Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % PreloadedCoachingData.conversationStarters.size)
    val currentStarter: StateFlow<String> = MutableStateFlow(PreloadedCoachingData.conversationStarters[_starterIndex.value]).also { flow ->
        viewModelScope.launch {
            _starterIndex.collect { idx ->
                flow.value = PreloadedCoachingData.conversationStarters[idx % PreloadedCoachingData.conversationStarters.size]
            }
        }
    }

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _selectedComplimentCategory = MutableStateFlow("Beauty")
    val selectedComplimentCategory: StateFlow<String> = _selectedComplimentCategory.asStateFlow()

    private val _complimentGirlName = MutableStateFlow("")
    val complimentGirlName: StateFlow<String> = _complimentGirlName.asStateFlow()

    private val _activeCompliment = MutableStateFlow(PreloadedCompliments.compliments.first())
    val activeCompliment: StateFlow<ComplimentEntity> = _activeCompliment.asStateFlow()

    private val _generatedComplimentText = MutableStateFlow<String?>(null)
    val generatedComplimentText: StateFlow<String?> = _generatedComplimentText.asStateFlow()

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            preferences.collect { prefs ->
                if (_selectedStyle.value.isBlank()) {
                    _selectedStyle.value = prefs.preferredStyle
                }
            }
        }
    }

    private val _dailyQuoteOffset = MutableStateFlow(0)
    val dailyQuoteOffset: StateFlow<Int> = _dailyQuoteOffset.asStateFlow()

    private val _dailyComplimentOffset = MutableStateFlow(0)
    val dailyComplimentOffset: StateFlow<Int> = _dailyComplimentOffset.asStateFlow()

    fun shuffleDailyQuote() {
        _dailyQuoteOffset.update { it + 1 + kotlin.random.Random.nextInt(1, 23) }
    }

    fun shuffleDailyCompliment() {
        _dailyComplimentOffset.update { it + 1 }
    }

    fun buildDailySnapshot(
        quoteList: List<QuoteEntity>,
        compList: List<ComplimentEntity>,
        quoteOffset: Int = 0,
        compOffset: Int = 0
    ): DailySnapshot {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val cloudDaily = _remoteDaily.value
        val quote = if (quoteList.isNotEmpty()) quoteList[(day + quoteOffset) % quoteList.size] else null
        val romanticPool = compList.filter { it.category.equals("Romantic", ignoreCase = true) }
            .ifEmpty { compList }
        val comp = if (romanticPool.isNotEmpty()) romanticPool[(day + compOffset) % romanticPool.size] else null
        return DailySnapshot(
            dateKey = todayDateKey,
            quoteText = if (quoteOffset == 0) {
                cloudDaily?.dailyQuote?.takeIf { it.isNotBlank() }
                    ?: quote?.text
                    ?: "Real confidence is calm consistency when nobody is keeping score."
            } else {
                quote?.text ?: "Real confidence is calm consistency when nobody is keeping score."
            },
            quoteAuthor = quote?.author ?: "Alex",
            complimentText = if (compOffset == 0) {
                cloudDaily?.dailyCompliment?.takeIf { it.isNotBlank() }
                    ?: comp?.text
                    ?: "Your calm energy makes everyone around you feel genuinely comfortable."
            } else {
                comp?.text ?: "Your calm energy makes everyone around you feel genuinely comfortable."
            },
            confidenceTip = cloudDaily?.dailyTip?.takeIf { it.isNotBlank() }
                ?: PreloadedCoachingData.dailyConfidenceTips[day % PreloadedCoachingData.dailyConfidenceTips.size],
            challenge = PreloadedCoachingData.dailyChallenges[day % PreloadedCoachingData.dailyChallenges.size]
        )
    }

    fun selectTab(tab: MainTab) {
        _showSettings.value = false
        _selectedTab.value = tab
    }

    fun openAlexChat(prefillStyle: String? = null) {
        if (prefillStyle != null) _selectedStyle.value = prefillStyle
        _alexSubTab.value = 0
        selectTab(MainTab.ALEX_AI)
    }

    fun openStarterAssistant() {
        _alexSubTab.value = 1
        selectTab(MainTab.ALEX_AI)
    }

    fun openReplyAssistant() {
        _alexSubTab.value = 2
        selectTab(MainTab.ALEX_AI)
    }

    fun openPractice() {
        _learnSubTab.value = 1
        selectTab(MainTab.LEARN)
    }

    fun setAlexSubTab(index: Int) {
        _alexSubTab.value = index
    }

    fun setLearnSubTab(index: Int) {
        _learnSubTab.value = index
    }

    fun setShowSettings(visible: Boolean) {
        _showSettings.value = visible
    }

    fun selectStyle(style: String) {
        _selectedStyle.value = style
        viewModelScope.launch { repository.setPreferredStyle(style) }
    }

    fun shuffleStarter() {
        _starterIndex.update { (it + 1) % PreloadedCoachingData.conversationStarters.size }
    }

    fun toggleChallengeDone() {
        viewModelScope.launch {
            repository.toggleChallengeCompleted(todayDateKey)
        }
    }

    fun notifyCopied() {
        _snackbarMessage.value = "Copied to clipboard"
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- Quotes & Compliments ---
    fun toggleQuoteFavourite(quote: QuoteEntity) {
        viewModelScope.launch {
            repository.toggleQuoteFavourite(quote)
        }
    }

    fun selectComplimentCategory(category: String) {
        _selectedComplimentCategory.value = category
        _generatedComplimentText.value = null
        val pool = compliments.value.filter { it.category == category }
        if (pool.isNotEmpty()) {
            _activeCompliment.value = pool.random()
        }
    }

    fun updateComplimentGirlName(name: String) {
        _complimentGirlName.value = name
    }

    fun generateNextCompliment() {
        val category = _selectedComplimentCategory.value
        val pool = compliments.value.filter { it.category == category }
        val useFreshTemplate = pool.isEmpty() || kotlin.random.Random.nextInt(100) < 35
        if (useFreshTemplate) {
            _generatedComplimentText.value =
                OfflineAlexEngine.generateUniqueCompliment(category, _complimentGirlName.value)
        } else {
            _generatedComplimentText.value = null
            val currentId = _activeCompliment.value.id
            val next = pool.filter { it.id != currentId }.randomOrNull() ?: pool.first()
            _activeCompliment.value = next
        }
    }

    fun toggleCurrentComplimentFavourite() {
        viewModelScope.launch {
            val custom = _generatedComplimentText.value
            if (custom != null) {
                val saved = repository.saveCustomComplimentFavourite(custom, _selectedComplimentCategory.value)
                _activeCompliment.value = saved
                _generatedComplimentText.value = null
                _snackbarMessage.value = "Saved to favourites"
            } else {
                val current = compliments.value.firstOrNull { it.id == _activeCompliment.value.id } ?: _activeCompliment.value
                repository.toggleComplimentFavourite(current)
                _activeCompliment.value = current.copy(isFavourite = !current.isFavourite)
            }
        }
    }

    fun toggleComplimentFavourite(comp: ComplimentEntity) {
        viewModelScope.launch {
            repository.toggleComplimentFavourite(comp)
            if (_activeCompliment.value.id == comp.id) {
                _activeCompliment.value = comp.copy(isFavourite = !comp.isFavourite)
            }
        }
    }

    // --- Alex AI Coach Chat ---
    fun sendCoachMessage(rawMessage: String, forceOffline: Boolean = false) {
        val message = rawMessage.trim()
        if (message.isEmpty()) return
        val style = _selectedStyle.value
        val shouldUseOnline = !forceOffline && isDeviceOnline.value && preferences.value.useOnlineAi

        if (!shouldUseOnline) {
            val reply = OfflineAlexEngine.generateCoachResponse(message, style)
            _aiStreamState.value = AiStreamState.Idle
            viewModelScope.launch {
                repository.recordChatTurn(message, reply, style, mode = "offline")
            }
            return
        }

        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Loading
            try {
                val result = onlineAi.streamCoachReply(
                    situation = message,
                    style = style,
                    onPartialText = { partial ->
                        _aiStreamState.value = AiStreamState.Streaming(message, partial, style)
                    }
                )
                result.fold(
                    onSuccess = { fullReply ->
                        _aiStreamState.value = AiStreamState.Idle
                        repository.recordChatTurn(message, fullReply, style, mode = "online")
                    },
                    onFailure = { err ->
                        Log.e("AlexViewModel", "Online AI failed", err)
                        _aiStreamState.value = AiStreamState.Error(
                            userMessage = message,
                            style = style,
                            message = err.localizedMessage ?: "Online AI is unavailable right now."
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun useOfflineForFailedPrompt(userMessage: String, style: String) {
        val reply = OfflineAlexEngine.generateCoachResponse(userMessage, style)
        _aiStreamState.value = AiStreamState.Idle
        viewModelScope.launch {
            repository.recordChatTurn(userMessage, reply, style, mode = "offline")
        }
    }

    fun dismissAiError() {
        _aiStreamState.value = AiStreamState.Idle
    }

    // --- "What Should I Reply?" ---
    fun updateReplyInput(text: String) {
        _replyState.update { it.copy(inputMessage = text, error = null) }
    }

    fun selectReplyStyle(style: String) {
        _replyState.update { it.copy(selectedStyle = style, error = null) }
        val currentInput = _replyState.value.inputMessage.trim()
        if (currentInput.isNotEmpty() && _replyState.value.result != null) {
            analyzeReply(currentInput, forceOffline = !(isDeviceOnline.value && preferences.value.useOnlineAi))
        }
    }

    fun analyzeReply(customInput: String? = null, forceOffline: Boolean = false) {
        val currentStyle = _replyState.value.selectedStyle
        val input = (customInput ?: _replyState.value.inputMessage).trim()
        if (input.isEmpty()) {
            _replyState.update { it.copy(error = "Paste or type a message she sent first.") }
            return
        }
        val shouldUseOnline = !forceOffline && isDeviceOnline.value && preferences.value.useOnlineAi
        if (!shouldUseOnline) {
            val offlineResult = OfflineAlexEngine.generateStyledReplies(input, currentStyle)
            _replyState.value = ReplyAssistantState(
                inputMessage = input,
                selectedStyle = currentStyle,
                isLoading = false,
                result = offlineResult
            )
            return
        }

        viewModelScope.launch {
            _replyState.value = ReplyAssistantState(
                inputMessage = input,
                selectedStyle = currentStyle,
                isLoading = true
            )
            try {
                val res = onlineAi.generateThreeStyledReplies(input, currentStyle)
                res.fold(
                    onSuccess = { analysis ->
                        _replyState.value = ReplyAssistantState(
                            inputMessage = input,
                            selectedStyle = currentStyle,
                            isLoading = false,
                            result = analysis
                        )
                    },
                    onFailure = { err ->
                        _replyState.value = ReplyAssistantState(
                            inputMessage = input,
                            selectedStyle = currentStyle,
                            isLoading = false,
                            error = err.localizedMessage ?: "Online analysis failed. Tap Run Offline to continue."
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    // --- Online Conversation Starter AI Assistant ("Openers AI") ---
    fun selectStarterSetting(setting: String) {
        _starterState.update { it.copy(selectedSetting = setting, openersError = null) }
    }

    fun updateStarterDetail(detail: String) {
        _starterState.update { it.copy(detailInput = detail, openersError = null) }
    }

    fun updateStarterQuestion(question: String) {
        _starterState.update { it.copy(questionInput = question, questionError = null) }
    }

    fun askStarterQuestion(overrideQuestion: String? = null, forceOffline: Boolean = false) {
        val current = _starterState.value
        val question = (overrideQuestion ?: current.questionInput).trim()
        if (question.isEmpty()) {
            _starterState.update { it.copy(questionError = "Ask a question about starting a conversation first.") }
            return
        }
        val setting = current.selectedSetting
        val style = _selectedStyle.value
        val shouldUseOnline = !forceOffline && isDeviceOnline.value && preferences.value.useOnlineAi

        if (!shouldUseOnline) {
            val offlineAnswer = OfflineAlexEngine.generateCoachResponse(
                "How to start a conversation ($setting): $question",
                style
            )
            _starterState.update {
                it.copy(
                    questionInput = question,
                    isAnsweringQuestion = false,
                    questionAnswer = offlineAnswer,
                    answerFromOnlineAi = false,
                    questionError = null
                )
            }
            viewModelScope.launch {
                repository.recordChatTurn(question, offlineAnswer, style, mode = "offline")
            }
            return
        }

        viewModelScope.launch {
            _starterState.update {
                it.copy(
                    questionInput = question,
                    isAnsweringQuestion = true,
                    questionAnswer = "",
                    questionError = null
                )
            }
            try {
                val res = onlineAi.streamStarterQuestionAnswer(
                    question = question,
                    setting = setting,
                    style = style,
                    onPartialText = { partial ->
                        _starterState.update {
                            it.copy(
                                questionAnswer = partial,
                                answerFromOnlineAi = true
                            )
                        }
                    }
                )
                res.fold(
                    onSuccess = { fullText ->
                        _starterState.update {
                            it.copy(
                                isAnsweringQuestion = false,
                                questionAnswer = fullText,
                                answerFromOnlineAi = true,
                                questionError = null
                            )
                        }
                        repository.recordChatTurn(question, fullText, style, mode = "online")
                    },
                    onFailure = { err ->
                        _starterState.update {
                            it.copy(
                                isAnsweringQuestion = false,
                                questionError = err.localizedMessage ?: "Online AI unavailable right now. Tap Answer Offline."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun generateStarterOpeners(forceOffline: Boolean = false) {
        val current = _starterState.value
        val style = _selectedStyle.value
        val shouldUseOnline = !forceOffline && isDeviceOnline.value && preferences.value.useOnlineAi

        if (!shouldUseOnline) {
            val offlineResult = OfflineAlexEngine.generateOfflineOpeners(
                setting = current.selectedSetting,
                detail = current.detailInput,
                style = style
            )
            _starterState.update {
                it.copy(
                    isGeneratingOpeners = false,
                    openersResult = offlineResult,
                    openersError = null
                )
            }
            return
        }

        viewModelScope.launch {
            _starterState.update { it.copy(isGeneratingOpeners = true, openersError = null) }
            try {
                val res = onlineAi.generateOnlineOpeners(
                    setting = current.selectedSetting,
                    detail = current.detailInput,
                    style = style
                )
                res.fold(
                    onSuccess = { result ->
                        _starterState.update {
                            it.copy(
                                isGeneratingOpeners = false,
                                openersResult = result,
                                openersError = null
                            )
                        }
                    },
                    onFailure = { err ->
                        _starterState.update {
                            it.copy(
                                isGeneratingOpeners = false,
                                openersError = err.localizedMessage ?: "Online opener generator unavailable. Tap Use Offline."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    // --- Interactive Conversation Practice ---
    fun startPracticeScenario(scenario: PracticeScenario) {
        _practiceState.value = PracticeState(
            activeScenario = scenario,
            messages = listOf(PracticeBubble(isUser = false, text = scenario.openingMessage)),
            latestScore = null
        )
    }

    fun exitPracticeScenario() {
        _practiceState.value = PracticeState()
    }

    fun sendPracticeReply(rawReply: String, forceOffline: Boolean = false) {
        val state = _practiceState.value
        val scenario = state.activeScenario ?: return
        val reply = rawReply.trim()
        if (reply.isEmpty()) return

        val lastPartner = state.messages.lastOrNull { !it.isUser }?.text ?: scenario.openingMessage
        val userTurns = state.messages.count { it.isUser }
        val updatedMessages = state.messages + PracticeBubble(isUser = true, text = reply)
        val shouldUseOnline = !forceOffline && isDeviceOnline.value && preferences.value.useOnlineAi

        if (!shouldUseOnline) {
            val feedback = OfflineAlexEngine.evaluatePracticeReply(scenario, reply, userTurns)
            applyPracticeFeedback(updatedMessages, feedback)
            return
        }

        viewModelScope.launch {
            _practiceState.update { it.copy(messages = updatedMessages, isEvaluating = true, error = null) }
            try {
                val res = onlineAi.evaluatePracticeTurn(scenario, reply, lastPartner)
                res.fold(
                    onSuccess = { fb -> applyPracticeFeedback(updatedMessages, fb) },
                    onFailure = { err ->
                        _practiceState.update {
                            it.copy(
                                isEvaluating = false,
                                error = err.localizedMessage ?: "Online feedback failed. Tap Retry Offline."
                            )
                        }
                    }
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun applyOfflinePracticeFallback() {
        val state = _practiceState.value
        val scenario = state.activeScenario ?: return
        val lastUser = state.messages.lastOrNull { it.isUser }?.text ?: return
        val userTurns = (state.messages.count { it.isUser } - 1).coerceAtLeast(0)
        val fb = OfflineAlexEngine.evaluatePracticeReply(scenario, lastUser, userTurns)
        applyPracticeFeedback(state.messages, fb)
    }

    private fun applyPracticeFeedback(messagesWithUser: List<PracticeBubble>, feedback: PracticeTurnFeedback) {
        val next = messagesWithUser + PracticeBubble(
            isUser = false,
            text = feedback.partnerReply,
            score = feedback.score,
            feedback = feedback.coachFeedback,
            alternative = feedback.betterAlternative,
            fromOnlineAi = feedback.fromOnlineAi
        )
        _practiceState.update {
            it.copy(
                messages = next,
                isEvaluating = false,
                error = null,
                latestScore = feedback.score
            )
        }
    }

    // --- Settings & Sync ---
    fun setUserName(name: String) {
        viewModelScope.launch {
            repository.setUserName(name)
            _snackbarMessage.value = "Greeting updated"
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setDailyNotifications(enabled: Boolean) {
        viewModelScope.launch { repository.setDailyNotifications(enabled) }
    }

    fun setUseOnlineAi(enabled: Boolean) {
        viewModelScope.launch { repository.setUseOnlineAi(enabled) }
    }

    fun setOfflineModeEntered(entered: Boolean) {
        viewModelScope.launch { repository.setOfflineModeEntered(entered) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllChatHistory()
            _snackbarMessage.value = "Conversation history cleared"
        }
    }

    fun syncCloudNow() {
        if (Firebase.auth.currentUser == null) {
            _syncMessage.value = "Sign in with Google to sync with Firestore."
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = null
            try {
                val res = repository.syncWithCloud(todayDateKey)
                res.fold(
                    onSuccess = { (summary, remotePair) ->
                        _remoteDaily.value = remotePair.first
                        _remoteSettings.value = remotePair.second
                        _syncMessage.value =
                            "Synced ↑${summary.uploadedFavourites} favs, ↑${summary.uploadedMessages} chats • ↓${summary.pulledFavourites} favs, ↓${summary.pulledMessages} chats"
                        _snackbarMessage.value = "Cloud sync complete"
                    },
                    onFailure = { err ->
                        _syncMessage.value = err.localizedMessage ?: "Cloud sync failed."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isSyncing.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkObserver.release()
    }
}
