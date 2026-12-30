package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.ai.ConversationSettings
import com.example.ai.ResponseStyles
import com.example.ui.theme.AmberOffline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoyalPurple

@Composable
fun OpenersAssistantPane(
    isOnlineAiActive: Boolean,
    selectedStyle: String,
    state: StarterAssistantState,
    onSelectSetting: (String) -> Unit,
    onSelectStyle: (String) -> Unit,
    onUpdateDetail: (String) -> Unit,
    onUpdateQuestion: (String) -> Unit,
    onGenerateOpeners: (Boolean) -> Unit,
    onAskQuestion: (String?, Boolean) -> Unit,
    onCopied: () -> Unit
) {
    val quickQuestions = listOf(
        "How do I start a conversation with a shy girl?",
        "What do I say after 'Hi' so it isn't awkward?",
        "How do I message my crush for the first time?",
        "How to approach a girl when I feel nervous?"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Online AI Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isOnlineAiActive) EmeraldOnline.copy(alpha = 0.12f)
                else AmberOffline.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.dp,
                    if (isOnlineAiActive) EmeraldOnline.copy(alpha = 0.35f)
                    else AmberOffline.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isOnlineAiActive) Icons.Rounded.AutoAwesome else Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = if (isOnlineAiActive) EmeraldOnline else AmberOffline,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isOnlineAiActive) {
                            "Connected to Gemini AI — ask anything about starting a conversation with a girl."
                        } else {
                            "You're offline or Online AI is paused. Connect to the internet for live Gemini coaching, or tap Offline Openers."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Open-Ended Q&A Card: Ask How to Start a Conversation
        item {
            GlassSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Ask How to Start a Conversation",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Ask any question about approaching, opening texts, DMs, or beating nerves.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = state.questionInput,
                        onValueChange = onUpdateQuestion,
                        placeholder = { Text("e.g., How do I start talking to my crush in class?") },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalPurple,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (state.questionInput.isNotBlank() && !state.isAnsweringQuestion) {
                                    onAskQuestion(null, false)
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("starter_question_input")
                    )

                    // Quick Tap Starter Questions
                    quickQuestions.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { q ->
                                Surface(
                                    shape = RoundedCornerShape(13.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(13.dp))
                                        .clickable(enabled = !state.isAnsweringQuestion) {
                                            onUpdateQuestion(q)
                                            onAskQuestion(q, false)
                                        }
                                ) {
                                    Text(
                                        text = q,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    GradientPillButton(
                        text = if (state.isAnsweringQuestion) "Thinking..." else "Ask AI Coach",
                        enabled = !state.isAnsweringQuestion,
                        onClick = { onAskQuestion(null, false) },
                        leadingIcon = {
                            if (state.isAnsweringQuestion) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("starter_ask_button")
                    )

                    if (!state.questionError.isNullOrBlank()) {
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
                                    text = state.questionError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { onAskQuestion(null, true) }) {
                                    Text("Answer Offline")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Streamed / Completed Answer Card
        if (state.questionAnswer.isNotBlank()) {
            item {
                GlassSurfaceCard(
                    cornerRadius = 20.dp,
                    borderColor = if (state.answerFromOnlineAi) EmeraldOnline.copy(alpha = 0.45f)
                    else ElectricBlue.copy(alpha = 0.4f)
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
                                    imageVector = if (state.answerFromOnlineAi) Icons.Rounded.AutoAwesome else Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = if (state.answerFromOnlineAi) EmeraldOnline else ElectricBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (state.answerFromOnlineAi) "ONLINE GEMINI COACH" else "OFFLINE COACH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.answerFromOnlineAi) EmeraldOnline else ElectricBlue
                                )
                            }
                            CardActionBar(
                                textToCopy = state.questionAnswer,
                                shareTitle = stringResource(R.string.share_reply_chooser),
                                onCopied = onCopied,
                                tagPrefix = "starter_answer"
                            )
                        }
                        Text(
                            text = state.questionAnswer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Tailored 3-Opener Generator by Setting
        item {
            GlassSurfaceCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Generate Opening Lines by Place",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Pick where you're meeting or texting her and get 3 natural opening lines + a timing tip.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Setting chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConversationSettings.all.forEach { setting ->
                            CategoryPillChip(
                                label = setting,
                                selected = setting == state.selectedSetting,
                                onClick = { onSelectSetting(setting) },
                                modifier = Modifier.testTag("setting_chip_${setting.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    // Vibe/Style chips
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
                                onClick = { onSelectStyle(style) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.detailInput,
                        onValueChange = onUpdateDetail,
                        label = { Text("Optional detail (what you noticed)") },
                        placeholder = { Text("e.g., she's reading a mystery novel or posted a beach story") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("starter_detail_input")
                    )

                    GradientPillButton(
                        text = if (state.isGeneratingOpeners) "Creating Openers..." else "Generate 3 Openers",
                        enabled = !state.isGeneratingOpeners,
                        onClick = { onGenerateOpeners(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_openers_button")
                    )

                    if (!state.openersError.isNullOrBlank()) {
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
                                    text = state.openersError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { onGenerateOpeners(true) }) {
                                    Text("Use Offline")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.isGeneratingOpeners) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        val result = state.openersResult
        if (result != null) {
            itemsIndexed(result.openers) { idx, line ->
                GlassSurfaceCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "OPENER ${idx + 1} • ${if (result.fromOnlineAi) "ONLINE AI" else "OFFLINE"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (result.fromOnlineAi) EmeraldOnline else ElectricBlue
                            )
                            CardActionBar(
                                textToCopy = line,
                                shareTitle = stringResource(R.string.share_reply_chooser),
                                onCopied = onCopied,
                                tagPrefix = "opener_$idx"
                            )
                        }
                        Text(
                            text = "\"$line\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                            Text("TIMING & FOLLOW-UP", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                        Text(result.timingTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Next move: ${result.followUpLine}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
