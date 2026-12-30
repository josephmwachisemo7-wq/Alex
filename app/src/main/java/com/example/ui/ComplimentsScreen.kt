package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ComplimentEntity
import com.example.data.seed.PreloadedCompliments
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.RoseFavourite
import com.example.ui.theme.RoyalPurple

@Composable
fun ComplimentsScreen(
    selectedCategory: String,
    girlName: String,
    activeCompliment: ComplimentEntity,
    generatedCustomText: String?,
    allCompliments: List<ComplimentEntity>,
    onSelectCategory: (String) -> Unit,
    onUpdateGirlName: (String) -> Unit,
    onGenerateAnother: () -> Unit,
    onToggleCurrentFavourite: () -> Unit,
    onToggleFavourite: (ComplimentEntity) -> Unit,
    onCopied: () -> Unit
) {
    var showSavedOnly by remember { mutableStateOf(false) }

    val displayedText = generatedCustomText ?: PreloadedCompliments.personalize(activeCompliment.text, girlName)
    val isCurrentFav = if (generatedCustomText != null) false else {
        allCompliments.firstOrNull { it.id == activeCompliment.id }?.isFavourite ?: activeCompliment.isFavourite
    }

    val filteredList = remember(allCompliments, selectedCategory, showSavedOnly) {
        if (showSavedOnly) allCompliments.filter { it.isFavourite }
        else allCompliments.filter { it.category == selectedCategory }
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Compliment Generator",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Personalize sincere compliments across ${PreloadedCompliments.categories.size} categories",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = { showSavedOnly = !showSavedOnly },
                        modifier = Modifier.testTag("compliments_toggle_saved")
                    ) {
                        Icon(
                            imageVector = if (showSavedOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = RoseFavourite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (showSavedOnly) "All" else "Saved", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            // Personalization Name Field
            item {
                OutlinedTextField(
                    value = girlName,
                    onValueChange = onUpdateGirlName,
                    label = { Text("Her name (optional)") },
                    placeholder = { Text("e.g., Maya") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricBlue) },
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
                        .testTag("compliment_name_input")
                )
            }

            // 11 Category Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PreloadedCompliments.categories.forEach { category ->
                        CategoryPillChip(
                            label = category,
                            selected = !showSavedOnly && selectedCategory == category,
                            onClick = {
                                showSavedOnly = false
                                onSelectCategory(category)
                            },
                            modifier = Modifier.testTag("comp_cat_${category.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }

            // Spotlight Generator Card
            if (!showSavedOnly) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(alexCardGradient())
                            .padding(22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = selectedCategory.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            AnimatedContent(
                                targetState = displayedText,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "compliment_swap"
                            ) { text ->
                                Text(
                                    text = "\"$text\"",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CardActionBar(
                                    textToCopy = displayedText,
                                    shareTitle = stringResource(R.string.share_compliment_chooser),
                                    isFavourite = isCurrentFav,
                                    onToggleFavourite = onToggleCurrentFavourite,
                                    onCopied = onCopied,
                                    tagPrefix = "spotlight_comp"
                                )
                                GradientPillButton(
                                    text = "GENERATE COMPLIMENT",
                                    onClick = onGenerateAnother,
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    },
                                    modifier = Modifier.testTag("generate_compliment_button")
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (showSavedOnly) "Favourite Compliments" else "More $selectedCategory Compliments",
                    subtitle = "${filteredList.size} ready offline"
                )
            }

            if (filteredList.isEmpty()) {
                item {
                    EmptyPlaceholderState(
                        title = "No saved compliments yet",
                        message = "Tap the heart icon on any compliment to keep it right here offline and synced to the cloud.",
                        icon = Icons.Outlined.AutoAwesome
                    )
                }
            } else {
                items(filteredList, key = { it.id }) { comp ->
                    val personalized = PreloadedCompliments.personalize(comp.text, girlName)
                    GlassSurfaceCard {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = comp.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                CardActionBar(
                                    textToCopy = personalized,
                                    shareTitle = stringResource(R.string.share_compliment_chooser),
                                    isFavourite = comp.isFavourite,
                                    onToggleFavourite = { onToggleFavourite(comp) },
                                    onCopied = onCopied,
                                    tagPrefix = "comp_${comp.id}"
                                )
                            }
                            Text(
                                text = personalized,
                                style = MaterialTheme.typography.bodyLarge,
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
