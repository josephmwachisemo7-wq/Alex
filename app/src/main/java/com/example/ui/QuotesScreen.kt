package com.example.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuoteEntity
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.RoyalPurple

private val QuoteCategories = listOf(
    "All", "Favourites", "Love", "Life", "Confidence", "Success",
    "Motivational", "Deep Emotional", "Friendship", "Relationship",
    "Self-Respect", "Wisdom"
)

@Composable
fun QuotesScreen(
    quotes: List<QuoteEntity>,
    onToggleFavourite: (QuoteEntity) -> Unit,
    onCopied: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var randomSeed by remember { mutableIntStateOf(0) }

    val filteredQuotes = remember(quotes, selectedCategory, searchQuery) {
        val query = searchQuery.trim().lowercase()
        quotes.filter { quote ->
            val matchesCat = when (selectedCategory) {
                "All" -> true
                "Favourites" -> quote.isFavourite
                else -> quote.category.equals(selectedCategory, ignoreCase = true)
            }
            val matchesQuery = query.isEmpty() ||
                quote.text.lowercase().contains(query) ||
                quote.author.lowercase().contains(query) ||
                quote.category.lowercase().contains(query)
            matchesCat && matchesQuery
        }
    }

    val spotlightQuote = remember(quotes, randomSeed) {
        if (quotes.isEmpty()) null else quotes[randomSeed % quotes.size]
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Quotes Library",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${quotes.size} curated quotes available offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search quotes, authors, or topics...") },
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
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quotes_search_input")
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuoteCategories.forEach { cat ->
                        CategoryPillChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            modifier = Modifier.testTag("quote_cat_${cat.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }

            // Random Quote Spotlight Card
            if (spotlightQuote != null && selectedCategory == "All" && searchQuery.isBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(alexCardGradient())
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                    Text("RANDOM QUOTE", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                                }
                                IconButton(
                                    onClick = {
                                        if (quotes.isNotEmpty()) {
                                            randomSeed = (randomSeed + 17 + kotlin.random.Random.nextInt(1, 30)) % quotes.size
                                        }
                                    },
                                    modifier = Modifier.testTag("random_quote_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Shuffle,
                                        contentDescription = stringResource(R.string.cd_shuffle),
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                            Text(
                                text = "\"${spotlightQuote.text}\"",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "— ${spotlightQuote.author} • ${spotlightQuote.category}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CardActionBar(
                                textToCopy = "\"${spotlightQuote.text}\" — ${spotlightQuote.author}",
                                shareTitle = stringResource(R.string.share_quote_chooser),
                                isFavourite = spotlightQuote.isFavourite,
                                onToggleFavourite = { onToggleFavourite(spotlightQuote) },
                                onCopied = onCopied,
                                tagPrefix = "spotlight_quote"
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (selectedCategory == "All") "Browse Library" else selectedCategory,
                    subtitle = "${filteredQuotes.size} quotes"
                )
            }

            if (filteredQuotes.isEmpty()) {
                item {
                    EmptyPlaceholderState(
                        title = if (selectedCategory == "Favourites") "No favourite quotes yet" else "No quotes found",
                        message = if (selectedCategory == "Favourites")
                            "Tap the heart icon on any quote to save it here offline and sync across devices."
                        else "Try another search term or pick a different category.",
                        icon = Icons.Outlined.FormatQuote
                    )
                }
            } else {
                items(filteredQuotes, key = { it.id }) { quote ->
                    GlassSurfaceCard {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = quote.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                CardActionBar(
                                    textToCopy = "\"${quote.text}\" — ${quote.author}",
                                    shareTitle = stringResource(R.string.share_quote_chooser),
                                    isFavourite = quote.isFavourite,
                                    onToggleFavourite = { onToggleFavourite(quote) },
                                    onCopied = onCopied,
                                    tagPrefix = "quote_${quote.id}"
                                )
                            }
                            Text(
                                text = "\"${quote.text}\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "— ${quote.author}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
