package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.ReplyStyles
import com.example.ai.ResponseStyles
import com.example.data.local.ChatHistoryEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoyalPurple

@Composable
fun AlexAiScreen(
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    isOnlineAiActive: Boolean,
    selectedStyle: String,
    onSelectStyle: (String) -> Unit,
    chatHistory: List<ChatHistoryEntity>,
    streamState: AiStreamState,
    onSendCoachMessage: (String, Boolean) -> Unit,
    onUseOfflinePrompt: (String, String) -> Unit,
    onDismissError: () -> Unit,
    starterState: StarterAssistantState,
    onSelectStarterSetting: (String) -> Unit,
    onUpdateStarterDetail: (String) -> Unit,
    onUpdateStarterQuestion: (String) -> Unit,
    onGenerateOpeners: (Boolean) -> Unit,
    onAskStarterQuestion: (String?, Boolean) -> Unit,
    replyState: ReplyAssistantState,
    onUpdateReplyInput: (String) -> Unit,
    onSelectReplyStyle: (String) -> Unit,
    onAnalyzeReply: (String?, Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onCopied: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                AlexLocalImage(
                    resId = R.drawable.img_alex_avatar,
                    contentDescription = stringResource(R.string.cd_alex_avatar),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
                Column {
                    Text(
                        text = "ALEX AI",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isOnlineAiActive) "Gemini + Offline Engine" else "Offline Coaching Engine",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (subTab == 0 && chatHistory.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("chat_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusModeBadge(isOnlineAiActive = isOnlineAiActive)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = subTab == 0,
                onClick = { onSelectSubTab(0) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                icon = { Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("alex_subtab_coach")
            ) {
                Text("AI Chat", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = subTab == 1,
                onClick = { onSelectSubTab(1) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("alex_subtab_openers")
            ) {
                Text("Openers AI", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = subTab == 2,
                onClick = { onSelectSubTab(2) },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                icon = { Icon(Icons.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("alex_subtab_reply")
            ) {
                Text("Replies", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
            targetState = subTab,
            label = "alex_subtab_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                0 -> CoachChatPane(
                    isOnlineAiActive = isOnlineAiActive,
                    selectedStyle = selectedStyle,
                    onSelectStyle = onSelectStyle,
                    chatHistory = chatHistory,
                    streamState = streamState,
                    onSendCoachMessage = onSendCoachMessage,
                    onUseOfflinePrompt = onUseOfflinePrompt,
                    onDismissError = onDismissError,
                    onCopied = onCopied
                )
                1 -> OpenersAssistantPane(
                    isOnlineAiActive = isOnlineAiActive,
                    selectedStyle = selectedStyle,
                    state = starterState,
                    onSelectSetting = onSelectStarterSetting,
                    onSelectStyle = onSelectStyle,
                    onUpdateDetail = onUpdateStarterDetail,
                    onUpdateQuestion = onUpdateStarterQuestion,
                    onGenerateOpeners = onGenerateOpeners,
                    onAskQuestion = onAskStarterQuestion,
                    onCopied = onCopied
                )
                else -> ReplyAssistantPane(
                    isOnlineAiActive = isOnlineAiActive,
                    state = replyState,
                    onUpdateInput = onUpdateReplyInput,
                    onSelectStyle = onSelectReplyStyle,
                    onAnalyze = onAnalyzeReply,
                    onCopied = onCopied
                )
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear conversation?") },
            text = { Text("This deletes your saved ALEX AI chat messages locally and from your synced account.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CoachChatPane(
    isOnlineAiActive: Boolean,
    selectedStyle: String,
    onSelectStyle: (String) -> Unit,
    chatHistory: List<ChatHistoryEntity>,
    streamState: AiStreamState,
    onSendCoachMessage: (String, Boolean) -> Unit,
    onUseOfflinePrompt: (String, String) -> Unit,
    onDismissError: () -> Unit,
    onCopied: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickSituations = listOf(
        "How do I approach a girl at a café?",
        "She replied 'Fine u?'",
        "Tell me a funny joke",
        "How to flirt naturally?",
        "How do I respect boundaries?",
        "How do I express my feelings?"
    )

    LaunchedEffect(chatHistory.size, streamState) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 8 Response Styles Horizontal Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ResponseStyles.all.forEach { style ->
                CategoryPillChip(
                    label = style,
                    selected = style == selectedStyle,
                    onClick = { onSelectStyle(style) },
                    modifier = Modifier.testTag("style_chip_${style.lowercase()}")
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (chatHistory.isEmpty() && streamState is AiStreamState.Idle) {
                item {
                    GlassSurfaceCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Ask Alex Anything",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pick a style above and describe your situation. Tap a quick prompt below to start:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            quickSituations.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { suggestion ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSendCoachMessage(suggestion, false) }
                                        ) {
                                            Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(11.dp),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(chatHistory, key = { it.id }) { turn ->
                ChatTurnBubble(turn = turn, onCopied = onCopied)
            }

            when (streamState) {
                is AiStreamState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Alex is thinking...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                is AiStreamState.Streaming -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            UserPromptBubble(streamState.userMessage)
                            AlexResponseCard(
                                text = streamState.partialReply,
                                style = streamState.style,
                                mode = "online",
                                onCopied = onCopied
                            )
                        }
                    }
                }
                is AiStreamState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Online AI Unavailable", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                                Text(streamState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = { onUseOfflinePrompt(streamState.userMessage, streamState.style) },
                                        colors = ButtonDefaults.textButtonColors(contentColor = ElectricBlue)
                                    ) {
                                        Icon(Icons.Outlined.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Use Offline Alex")
                                    }
                                    TextButton(onClick = onDismissError) {
                                        Text("Dismiss")
                                    }
                                }
                            }
                        }
                    }
                }
                is AiStreamState.Idle -> Unit
            }
        }

        // Composer Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = {
                    Text(
                        if (isOnlineAiActive) "Describe your situation..." else "Ask offline Alex...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (prompt.isNotBlank()) {
                            onSendCoachMessage(prompt, false)
                            prompt = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("alex_prompt_input")
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(alexAccentBrush()),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        if (prompt.isNotBlank()) {
                            onSendCoachMessage(prompt, false)
                            prompt = ""
                        }
                    },
                    modifier = Modifier.testTag("alex_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatTurnBubble(turn: ChatHistoryEntity, onCopied: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        UserPromptBubble(turn.userMessage)
        AlexResponseCard(
            text = turn.alexResponse,
            style = turn.style,
            mode = turn.mode,
            onCopied = onCopied
        )
    }
}

@Composable
private fun UserPromptBubble(text: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun AlexResponseCard(
    text: String,
    style: String,
    mode: String,
    onCopied: () -> Unit
) {
    GlassSurfaceCard(
        cornerRadius = 20.dp,
        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (mode == "online") Icons.Rounded.AutoAwesome else Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = if (mode == "online") EmeraldOnline else ElectricBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "$style • ${if (mode == "online") "ONLINE AI" else "OFFLINE"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mode == "online") EmeraldOnline else ElectricBlue
                    )
                }
                CardActionBar(
                    textToCopy = text,
                    shareTitle = stringResource(R.string.share_reply_chooser),
                    onCopied = onCopied,
                    tagPrefix = "chat_reply"
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReplyAssistantPane(
    isOnlineAiActive: Boolean,
    state: ReplyAssistantState,
    onUpdateInput: (String) -> Unit,
    onSelectStyle: (String) -> Unit,
    onAnalyze: (String?, Boolean) -> Unit,
    onCopied: () -> Unit
) {
    val quickSamples = listOf("Fine u?", "Hey", "Okay", "Hmm", "I'm bored", "Sorry late reply")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassSurfaceCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "What Should I Reply?",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Paste a message she sent, pick a response style, and ALEX generates 3 natural replies.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReplyStyles.all.forEach { style ->
                            CategoryPillChip(
                                label = style,
                                selected = state.selectedStyle == style,
                                onClick = { onSelectStyle(style) },
                                modifier = Modifier.testTag("reply_style_${style.lowercase()}")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.inputMessage,
                        onValueChange = onUpdateInput,
                        label = { Text("Her message") },
                        placeholder = { Text("e.g., Fine u?") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reply_assistant_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickSamples.forEach { sample ->
                            CategoryPillChip(
                                label = sample,
                                selected = state.inputMessage.equals(sample, ignoreCase = true),
                                onClick = {
                                    onUpdateInput(sample)
                                    onAnalyze(sample, false)
                                }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradientPillButton(
                            text = if (state.isLoading) "Generating..." else "Generate 3 ${state.selectedStyle} Replies",
                            enabled = !state.isLoading,
                            onClick = { onAnalyze(null, false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("generate_replies_button")
                        )
                    }
                    if (!state.error.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { onAnalyze(null, true) }) {
                                    Text("Run Offline")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        val result = state.result
        if (result != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (result.fromOnlineAi) "ALEX ANALYSIS • ONLINE AI" else "ALEX ANALYSIS • OFFLINE ENGINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (result.fromOnlineAi) EmeraldOnline else ElectricBlue
                        )
                        Text(result.analysis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }

            items(result.replies, key = { it.style }) { option ->
                GlassSurfaceCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option.style.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            CardActionBar(
                                textToCopy = option.text,
                                shareTitle = stringResource(R.string.share_reply_chooser),
                                onCopied = onCopied,
                                tagPrefix = "reply_${option.style.lowercase()}"
                            )
                        }
                        Text(
                            text = "\"${option.text}\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else if (!state.isLoading) {
            item {
                EmptyPlaceholderState(
                    title = "Ready to analyze",
                    message = if (isOnlineAiActive) "Tap a sample text like \"Fine u?\" or paste any message for instant Gemini or offline suggestions."
                    else "Tap a sample text like \"Fine u?\" or paste any message — works completely offline.",
                    icon = Icons.Rounded.Reply
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
