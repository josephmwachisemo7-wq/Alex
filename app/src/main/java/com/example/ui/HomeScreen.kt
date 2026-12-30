package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ComplimentEntity
import com.example.data.local.ConversationTipEntity
import com.example.data.local.QuoteEntity
import com.example.data.remote.RemoteAppSettings
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RoyalPurple

@Composable
fun HomeScreen(
    userName: String,
    isOnlineAiActive: Boolean,
    dailySnapshot: DailySnapshot,
    conversationStarter: String,
    challengeCompleted: Boolean,
    remoteSettings: RemoteAppSettings?,
    favouriteCount: Int,
    quotes: List<QuoteEntity>,
    compliments: List<ComplimentEntity>,
    tips: List<ConversationTipEntity>,
    onTalkToAlex: () -> Unit,
    onOpenStarterAssistant: () -> Unit,
    onOpenReplyAssistant: () -> Unit,
    onOpenPractice: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenCompliments: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenSettings: () -> Unit,
    onShuffleStarter: () -> Unit,
    onShuffleDailyQuote: () -> Unit,
    onShuffleDailyCompliment: () -> Unit,
    onToggleChallenge: () -> Unit,
    onCopied: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val cleanQuery = searchQuery.trim().lowercase()
    val matchingQuotes = remember(quotes, cleanQuery) {
        if (cleanQuery.isEmpty()) emptyList()
        else quotes.filter {
            it.text.lowercase().contains(cleanQuery) ||
                it.author.lowercase().contains(cleanQuery) ||
                it.category.lowercase().contains(cleanQuery)
        }.take(4)
    }
    val matchingCompliments = remember(compliments, cleanQuery) {
        if (cleanQuery.isEmpty()) emptyList()
        else compliments.filter {
            it.text.lowercase().contains(cleanQuery) ||
                it.category.lowercase().contains(cleanQuery)
        }.take(4)
    }
    val matchingTips = remember(tips, cleanQuery) {
        if (cleanQuery.isEmpty()) emptyList()
        else tips.filter {
            it.title.lowercase().contains(cleanQuery) ||
                it.description.lowercase().contains(cleanQuery) ||
                it.category.lowercase().contains(cleanQuery)
        }.take(3)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (userName.isNotBlank()) "Hey $userName" else stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.welcome_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusModeBadge(isOnlineAiActive = isOnlineAiActive)
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Global Offline Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search quotes, compliments, guides...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlue) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }

            if (cleanQuery.isNotEmpty()) {
                val totalMatches = matchingQuotes.size + matchingCompliments.size + matchingTips.size
                if (totalMatches == 0) {
                    item {
                        EmptyPlaceholderState(
                            title = "No matches found",
                            message = "Try searching for \"love\", \"confidence\", \"flirt\", or \"boundaries\".",
                            icon = Icons.Outlined.Search
                        )
                    }
                } else {
                    if (matchingTips.isNotEmpty()) {
                        item { SectionHeader(title = "Guides", subtitle = "${matchingTips.size} shown") }
                        items(matchingTips.size) { idx ->
                            val tip = matchingTips[idx]
                            GlassSurfaceCard(onClick = onOpenLearn) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(tip.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                                    Text(tip.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(tip.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    if (matchingQuotes.isNotEmpty()) {
                        item { SectionHeader(title = "Quotes", subtitle = "${matchingQuotes.size} shown") }
                        items(matchingQuotes.size) { idx ->
                            val quote = matchingQuotes[idx]
                            GlassSurfaceCard(onClick = onOpenQuotes) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(quote.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        CardActionBar(
                                            textToCopy = "\"${quote.text}\" — ${quote.author}",
                                            shareTitle = stringResource(R.string.share_quote_chooser),
                                            onCopied = onCopied,
                                            tagPrefix = "home_srch_q_$idx"
                                        )
                                    }
                                    Text("\"${quote.text}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    if (matchingCompliments.isNotEmpty()) {
                        item { SectionHeader(title = "Compliments", subtitle = "${matchingCompliments.size} shown") }
                        items(matchingCompliments.size) { idx ->
                            val comp = matchingCompliments[idx]
                            GlassSurfaceCard(onClick = onOpenCompliments) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(comp.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                        CardActionBar(
                                            textToCopy = comp.text,
                                            shareTitle = stringResource(R.string.share_compliment_chooser),
                                            onCopied = onCopied,
                                            tagPrefix = "home_srch_c_$idx"
                                        )
                                    }
                                    Text(comp.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Remote Announcement (if published via Firestore app_settings)
            val announcement = remoteSettings?.announcement
            if (!announcement.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                            Text(announcement, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
            }

            // Hero Banner Card with "Talk to Alex"
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(194.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    AlexLocalImage(
                        resId = R.drawable.img_hero_alex,
                        contentDescription = stringResource(R.string.cd_alex_hero),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE6090814),
                                        Color(0x99120D28),
                                        Color(0x22090814)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AlexLocalImage(
                                resId = R.drawable.img_alex_avatar,
                                contentDescription = stringResource(R.string.cd_alex_avatar),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = "Your Personal Wingman",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricBlue
                                )
                                Text(
                                    text = if (isOnlineAiActive) "Gemini AI + Offline Engine Ready" else "100% Offline Engine Active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFDCD8F8)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Stuck on a text or nervous to say hi?",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2
                            )
                            GradientPillButton(
                                text = stringResource(R.string.cta_talk_to_alex),
                                onClick = onTalkToAlex,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier.testTag("talk_to_alex_button")
                            )
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Openers AI",
                        subtitle = "Start a chat",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = EmeraldOnline,
                        onClick = onOpenStarterAssistant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_openers_tile")
                    )
                    QuickActionTile(
                        title = "Reply Help",
                        subtitle = "3 replies",
                        icon = Icons.Outlined.ChatBubbleOutline,
                        accent = ElectricBlue,
                        onClick = onOpenReplyAssistant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_reply_tile")
                    )
                    QuickActionTile(
                        title = "Practice",
                        subtitle = "6 scenarios",
                        icon = Icons.Rounded.Forum,
                        accent = RoyalPurple,
                        onClick = onOpenPractice,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_practice_tile")
                    )
                }
            }

            // Daily Confidence Challenge (Interactive!)
            item {
                val cardBorder by animateColorAsState(
                    targetValue = if (challengeCompleted) EmeraldOnline.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    label = "challenge_border"
                )
                GlassSurfaceCard(
                    borderColor = cardBorder,
                    onClick = onToggleChallenge,
                    modifier = Modifier.testTag("daily_challenge_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (challengeCompleted) EmeraldOnline.copy(alpha = 0.16f)
                                    else RoyalPurple.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (challengeCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (challengeCompleted) EmeraldOnline else RoyalPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (challengeCompleted) "DAILY CHALLENGE • COMPLETED" else "DAILY CONFIDENCE CHALLENGE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (challengeCompleted) EmeraldOnline else MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = dailySnapshot.challenge,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (challengeCompleted) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Random Conversation Starter
            item {
                GlassSurfaceCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Psychology, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "CONVERSATION STARTER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricBlue
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onShuffleStarter,
                                    modifier = Modifier.testTag("shuffle_starter_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = stringResource(R.string.cd_shuffle),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                CardActionBar(
                                    textToCopy = conversationStarter,
                                    shareTitle = "Share starter",
                                    onCopied = onCopied,
                                    tagPrefix = "starter"
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"$conversationStarter\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Daily Quote
            item {
                GlassSurfaceCard(onClick = onOpenQuotes) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(19.dp))
                                Text("DAILY QUOTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onShuffleDailyQuote,
                                    modifier = Modifier.testTag("home_random_quote_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = "Random quote",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                CardActionBar(
                                    textToCopy = "\"${dailySnapshot.quoteText}\" — ${dailySnapshot.quoteAuthor}",
                                    shareTitle = stringResource(R.string.share_quote_chooser),
                                    onCopied = onCopied,
                                    tagPrefix = "daily_quote"
                                )
                            }
                        }
                        Text(
                            text = "\"${dailySnapshot.quoteText}\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "— ${dailySnapshot.quoteAuthor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Random Romantic Compliment
            item {
                GlassSurfaceCard(onClick = onOpenCompliments) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                Text("ROMANTIC COMPLIMENT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onShuffleDailyCompliment,
                                    modifier = Modifier.testTag("home_random_compliment_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = "Random compliment",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                CardActionBar(
                                    textToCopy = dailySnapshot.complimentText,
                                    shareTitle = stringResource(R.string.share_compliment_chooser),
                                    onCopied = onCopied,
                                    tagPrefix = "daily_compliment"
                                )
                            }
                        }
                        Text(
                            text = dailySnapshot.complimentText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Daily Confidence Tip
            item {
                GlassSurfaceCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DAILY CONFIDENCE TIP", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dailySnapshot.confidenceTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
