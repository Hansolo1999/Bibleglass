package com.selah.bible.ui.screens.home

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.selah.bible.domain.model.DailyVerse
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.ReadingHistoryItem
import com.selah.bible.domain.model.Testament
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassIconButton
import com.selah.bible.ui.components.GlassPrimaryButton
import com.selah.bible.ui.components.GlassSectionLabel
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.theme.SelahTheme
import com.selah.bible.ui.theme.toReadingTextStyle

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    readingFont: ReadingFont,
    onOpenChapter: (bookNumber: Int, chapter: Int, verse: Int?) -> Unit,
    onOpenBible: (initialTestament: Testament?) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettingsImport: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val glass = SelahTheme.glass
    val context = LocalContext.current

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -16 })
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.formattedDate.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.accent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.greeting,
                            style = MaterialTheme.typography.displaySmall,
                            color = glass.textPrimary
                        )
                    }

                    GlassSurface(
                        shape = RoundedCornerShape(50),
                        elevation = GlassElevation.STRONG,
                        accented = state.hasTranslations,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        onClick = onOpenSettingsImport
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = state.activeTranslation?.code ?: "Offline",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Daily Verse Hero Card
        item {
            if (state.dailyVerse != null) {
                DailyVerseCard(
                    dailyVerse = state.dailyVerse!!,
                    readingFont = readingFont,
                    onOpen = {
                        val daily = state.dailyVerse!!
                        onOpenChapter(daily.verse.bookNumber, daily.verse.chapter, daily.verse.verse)
                    },
                    onBookmark = {
                        viewModel.toggleDailyVerseBookmark()
                        onShowMessage("Daily verse bookmark updated")
                    },
                    onShare = {
                        val daily = state.dailyVerse!!
                        val shareText = "\"${daily.verse.text}\"\n— ${daily.bookName} ${daily.verse.chapter}:${daily.verse.verse} (${daily.translationCode})"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share verse"))
                    }
                )
            } else {
                DailyVerseEmptyCard(onImportClick = onOpenSettingsImport)
            }
        }

        // Continue Reading Card
        item {
            ContinueReadingCard(
                item = state.continueReading,
                translationCode = state.activeTranslation?.code,
                hasTranslations = state.hasTranslations,
                onClick = {
                    val item = state.continueReading
                    if (item != null) {
                        onOpenChapter(item.bookNumber, item.chapter, item.verse)
                    } else if (state.hasTranslations) {
                        onOpenBible(null)
                    } else {
                        onOpenSettingsImport()
                    }
                }
            )
        }

        // Recently Opened Strip
        if (state.recentChapters.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassSectionLabel(text = "Recently Opened")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(state.recentChapters, key = { "${it.translationId}-${it.bookNumber}-${it.chapter}" }) { entry ->
                            RecentChapterChip(
                                entry = entry,
                                onClick = { onOpenChapter(entry.bookNumber, entry.chapter, entry.verse) }
                            )
                        }
                    }
                }
            }
        }

        // Quick Bible Access Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassSectionLabel(text = "Quick Access")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessTile(
                        title = "Old Testament",
                        subtitle = if (state.hasTranslations) "Browse books" else "Ready to import",
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        onClick = { onOpenBible(Testament.OLD) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = "New Testament",
                        subtitle = if (state.hasTranslations) "Browse books" else "Ready to import",
                        icon = Icons.Outlined.AutoAwesome,
                        onClick = { onOpenBible(Testament.NEW) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessTile(
                        title = "Offline Search",
                        subtitle = "Words & references",
                        icon = Icons.Outlined.Search,
                        onClick = onOpenSearch,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = "Library",
                        subtitle = "${state.bookmarkCount} saved · ${state.noteCount} notes",
                        icon = Icons.Outlined.Bookmarks,
                        onClick = onOpenLibrary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyVerseCard(
    dailyVerse: DailyVerse,
    readingFont: ReadingFont,
    onOpen: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit
) {
    val glass = SelahTheme.glass

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        elevation = GlassElevation.STRONG,
        accented = true,
        contentPadding = PaddingValues(22.dp),
        onClick = onOpen
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(glass.accentContainer)
                            .border(1.dp, glass.borderAccent.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "VERSE OF THE DAY",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.accent
                    )
                }

                Text(
                    text = dailyVerse.translationCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = dailyVerse.verse.text,
                style = readingFont.toReadingTextStyle(fontSizeSp = 20f, lineSpacingMultiplier = 1.56f),
                color = glass.textPrimary
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${dailyVerse.bookName} ${dailyVerse.verse.chapter}:${dailyVerse.verse.verse}",
                    style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                    color = glass.accentSoft
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassIconButton(
                        icon = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark daily verse",
                        onClick = onBookmark,
                        size = 38.dp
                    )
                    GlassIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = "Share daily verse",
                        onClick = onShare,
                        size = 38.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyVerseEmptyCard(onImportClick: () -> Unit) {
    val glass = SelahTheme.glass

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        elevation = GlassElevation.STRONG,
        accented = true,
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(glass.accentContainer)
                        .border(1.dp, glass.borderAccent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "VERSE OF THE DAY",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Your quiet reading sanctuary is ready.",
                style = MaterialTheme.typography.headlineMedium,
                color = glass.textPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Import an offline Bible translation file to illuminate your daily verse, full-text search, and chapter reading.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary
            )

            Spacer(Modifier.height(20.dp))

            GlassPrimaryButton(
                text = "Import Translation",
                icon = Icons.Outlined.FileUpload,
                onClick = onImportClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ContinueReadingCard(
    item: ReadingHistoryItem?,
    translationCode: String?,
    hasTranslations: Boolean,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = GlassElevation.STANDARD,
        contentPadding = PaddingValues(18.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(glass.accentContainer, glass.surfaceStrongBottom)
                        )
                    )
                    .border(1.dp, glass.borderAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = glass.accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CONTINUE READING",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = when {
                        item != null -> "${item.bookName} ${item.chapter}"
                        hasTranslations -> "Open the Bible"
                        else -> "No translation loaded yet"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        item != null -> "Verse ${item.verse}${translationCode?.let { " · $it" } ?: ""}"
                        hasTranslations -> "Begin your first chapter"
                        else -> "Tap to import a local .json, .tsv, or .txt file"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(glass.surfaceStrongTop)
                    .border(1.dp, glass.borderTop.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Open",
                    tint = glass.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun RecentChapterChip(
    entry: ReadingHistoryItem,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass
    GlassSurface(
        shape = RoundedCornerShape(18.dp),
        elevation = GlassElevation.SUBTLE,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "${entry.bookName} ${entry.chapter}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = "Verse ${entry.verse}",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = SelahTheme.glass
    GlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        elevation = GlassElevation.STANDARD,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.accentContainer)
                    .border(1.dp, glass.borderAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = glass.accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
