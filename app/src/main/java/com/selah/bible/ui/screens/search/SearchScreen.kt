package com.selah.bible.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.SearchResultItem
import com.selah.bible.domain.model.Testament
import com.selah.bible.domain.util.SearchTextFormatter
import com.selah.bible.ui.components.GlassChip
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassEmptyState
import com.selah.bible.ui.components.GlassSectionLabel
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.theme.SelahTheme
import com.selah.bible.ui.theme.toReadingTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    readingFont: ReadingFont,
    onOpenResult: (bookNumber: Int, chapter: Int, verse: Int) -> Unit,
    onOpenSettingsImport: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val glass = SelahTheme.glass

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "OFFLINE INDEX",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.accent
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.displaySmall,
                        color = glass.textPrimary
                    )
                }

                state.activeTranslation?.let { trans ->
                    GlassSurface(
                        shape = RoundedCornerShape(50),
                        elevation = GlassElevation.SUBTLE,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = trans.code,
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.accent
                        )
                    }
                }
            }

            // Frosted Search Bar
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Word, phrase, or reference (e.g. John 3:16)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = glass.accent
                    )
                },
                trailingIcon = {
                    when {
                        state.isSearching -> CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = glass.accent
                        )
                        state.query.isNotEmpty() -> Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            tint = glass.textSecondary,
                            modifier = Modifier.clickable(onClick = viewModel::clearQuery)
                        )
                    }
                },
                singleLine = true,
                enabled = state.hasTranslations,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.submitSearch() }),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = glass.borderAccent,
                    unfocusedBorderColor = glass.borderTop.copy(alpha = 0.28f),
                    disabledBorderColor = glass.borderTop.copy(alpha = 0.14f),
                    focusedTextColor = glass.textPrimary,
                    unfocusedTextColor = glass.textPrimary,
                    focusedPlaceholderColor = glass.textTertiary,
                    unfocusedPlaceholderColor = glass.textTertiary,
                    cursorColor = glass.accent,
                    focusedContainerColor = if (glass.isDark) Color(0x1EFFFFFF) else Color(0xAAFFFFFF),
                    unfocusedContainerColor = if (glass.isDark) Color(0x12FFFFFF) else Color(0x70FFFFFF),
                    disabledContainerColor = if (glass.isDark) Color(0x0AFFFFFF) else Color(0x40FFFFFF)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (state.hasTranslations) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip(
                        label = "All",
                        selected = state.testamentFilter == null,
                        onClick = { viewModel.onFilterChange(null) }
                    )
                    GlassChip(
                        label = "Old Testament",
                        selected = state.testamentFilter == Testament.OLD,
                        onClick = { viewModel.onFilterChange(Testament.OLD) }
                    )
                    GlassChip(
                        label = "New Testament",
                        selected = state.testamentFilter == Testament.NEW,
                        onClick = { viewModel.onFilterChange(Testament.NEW) }
                    )
                }
            }
        }

        if (!state.hasTranslations) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "Search Awaits a Translation",
                    description = "Once you import a local Bible file, every word, phrase, and reference becomes instantly searchable offline with full-text indexing.",
                    primaryActionLabel = "Import Translation",
                    primaryActionIcon = Icons.Outlined.FileUpload,
                    onPrimaryAction = onOpenSettingsImport
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.query.isBlank()) {
                    if (state.recentSearches.isNotEmpty()) {
                        item {
                            GlassSectionLabel(
                                text = "Recent Searches",
                                trailing = {
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = glass.accent,
                                        modifier = Modifier.clickable(onClick = viewModel::clearRecentSearches)
                                    )
                                }
                            )
                        }
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.recentSearches.forEach { recent ->
                                    GlassSurface(
                                        shape = RoundedCornerShape(50),
                                        elevation = GlassElevation.SUBTLE,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        onClick = { viewModel.useRecentSearch(recent) }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.History,
                                                contentDescription = null,
                                                tint = glass.textTertiary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = recent,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = glass.textPrimary
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Remove",
                                                tint = glass.textTertiary,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clickable { viewModel.removeRecentSearch(recent) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        GlassSurface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            elevation = GlassElevation.SUBTLE,
                            contentPadding = PaddingValues(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Search Tips",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = glass.accent
                                )
                                Text(
                                    text = "• Type a reference like \"Book 3:16\" or \"Ps 23\" to jump straight to a passage.\n• Enter single words or full phrases to highlight matches across the active translation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                    }
                } else if (state.hasExecutedSearch && state.results.isEmpty() && !state.isSearching) {
                    item {
                        GlassEmptyState(
                            icon = Icons.Outlined.Search,
                            title = "No Matches Found",
                            description = "No verses matched \"${state.query}\" in the current filter. Try a shorter phrase or switch testament scope."
                        )
                    }
                } else {
                    if (state.results.isNotEmpty()) {
                        item {
                            GlassSectionLabel(
                                text = "${state.results.size} ${if (state.results.size == 1) "Result" else "Results"}"
                            )
                        }
                    }

                    items(state.results, key = { "${it.verseId}-${it.isReferenceMatch}" }) { result ->
                        SearchResultCard(
                            result = result,
                            query = state.query,
                            readingFont = readingFont,
                            onClick = {
                                viewModel.submitSearch()
                                onOpenResult(result.bookNumber, result.chapter, result.verse)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: SearchResultItem,
    query: String,
    readingFont: ReadingFont,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass
    val highlightRanges = remember(result.text, query) {
        SearchTextFormatter.findHighlightRanges(result.text, query)
    }
    val annotatedText = remember(result.text, highlightRanges, glass.highlightFill, glass.accent) {
        buildAnnotatedString {
            append(result.text)
            for (range in highlightRanges) {
                addStyle(
                    style = SpanStyle(
                        background = glass.highlightFill,
                        color = glass.accent,
                        fontWeight = FontWeight.SemiBold
                    ),
                    start = range.start,
                    end = range.endExclusive
                )
            }
        }
    }

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = if (result.isReferenceMatch) GlassElevation.STRONG else GlassElevation.STANDARD,
        accented = result.isReferenceMatch,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = result.referenceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.accent
                    )
                    if (result.isReferenceMatch) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(glass.accentContainer)
                                .border(1.dp, glass.borderAccent.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Reference",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Open passage",
                    tint = glass.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = annotatedText,
                style = readingFont.toReadingTextStyle(fontSizeSp = 15.5f, lineSpacingMultiplier = 1.5f),
                color = glass.textPrimary
            )
        }
    }
}
