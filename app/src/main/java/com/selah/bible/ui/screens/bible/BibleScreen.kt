package com.selah.bible.ui.screens.bible

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.selah.bible.domain.model.ChapterContent
import com.selah.bible.domain.model.UserPreferences
import com.selah.bible.domain.model.Verse
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassEmptyState
import com.selah.bible.ui.components.GlassIconButton
import com.selah.bible.ui.components.GlassSecondaryButton
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.components.NoteEditorDialog
import com.selah.bible.ui.theme.SelahTheme
import com.selah.bible.ui.theme.toReadingTextStyle
import kotlinx.coroutines.delay

@Composable
fun BibleScreen(
    viewModel: BibleViewModel,
    preferences: UserPreferences,
    onOpenSettingsImport: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val glass = SelahTheme.glass
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var noteDialogOpen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        if (!state.hasTranslations && !state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassEmptyState(
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    title = "No Bible Loaded Yet",
                    description = "Selah keeps your reading completely offline. Import a Bible translation file (.json, .tsv, or .txt) from Settings to start reading.",
                    primaryActionLabel = "Import Translation",
                    primaryActionIcon = Icons.Outlined.FileUpload,
                    onPrimaryAction = onOpenSettingsImport
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Floating Glass Reader Header Bar
                val content = state.chapterContent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassIconButton(
                        icon = Icons.Outlined.ChevronLeft,
                        contentDescription = "Previous chapter",
                        enabled = content?.hasPreviousChapter == true,
                        onClick = viewModel::goToPreviousChapter,
                        size = 42.dp
                    )

                    GlassSurface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        elevation = GlassElevation.STRONG,
                        accented = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        onClick = { viewModel.openPicker() }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (content != null) {
                                    "${content.book.name} ${content.chapter}"
                                } else {
                                    "Choose Passage"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Open book picker",
                                tint = glass.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    GlassIconButton(
                        icon = Icons.Outlined.TextFields,
                        contentDescription = "Adjust reading size",
                        active = state.showTypographySheet,
                        onClick = { viewModel.toggleTypographySheet(!state.showTypographySheet) },
                        size = 42.dp
                    )

                    GlassIconButton(
                        icon = Icons.Outlined.ChevronRight,
                        contentDescription = "Next chapter",
                        enabled = content?.hasNextChapter == true,
                        onClick = viewModel::goToNextChapter,
                        size = 42.dp
                    )
                }

                // Inline Quick Typography Bar
                AnimatedVisibility(
                    visible = state.showTypographySheet,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { -20 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { -20 })
                ) {
                    QuickTypographyControl(
                        fontSizeSp = preferences.fontSizeSp,
                        lineSpacing = preferences.lineSpacingMultiplier,
                        onFontSizeChange = viewModel::setFontSize,
                        onLineSpacingChange = viewModel::setLineSpacing,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                // Main Scripture Reader
                if (content != null) {
                    AnimatedContent(
                        targetState = content.book.bookNumber to content.chapter,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "chapter_transition",
                        modifier = Modifier.weight(1f)
                    ) { _ ->
                        ChapterReaderContent(
                            content = content,
                            preferences = preferences,
                            selectedVerses = state.selectedVerses,
                            highlightedVerse = state.highlightedVerse,
                            onToggleVerse = viewModel::toggleVerseSelection,
                            onPreviousChapter = viewModel::goToPreviousChapter,
                            onNextChapter = viewModel::goToNextChapter,
                            onClearHighlight = viewModel::clearHighlight
                        )
                    }
                }
            }

            // Floating Verse Selection Glass Action Bar
            AnimatedVisibility(
                visible = state.hasSelection,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 104.dp)
            ) {
                VerseSelectionBar(
                    selectedCount = state.selectedVerses.size,
                    referenceLabel = viewModel.selectedReferenceLabel(),
                    onCopy = {
                        val text = viewModel.formatSelectedTextForCopyOrShare()
                        clipboard.setText(AnnotatedString(text))
                        viewModel.clearSelection()
                        onShowMessage("Copied to clipboard")
                    },
                    onShare = {
                        val text = viewModel.formatSelectedTextForCopyOrShare()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share passage"))
                        viewModel.clearSelection()
                    },
                    onBookmark = {
                        viewModel.bookmarkSelectedVerses(onShowMessage)
                    },
                    onNote = {
                        noteDialogOpen = true
                    },
                    onClear = viewModel::clearSelection
                )
            }
        }
    }

    if (state.pickerOpen) {
        BookChapterPickerSheet(
            books = state.books,
            selectedTestament = state.pickerTestament,
            currentBookNumber = state.chapterContent?.book?.bookNumber,
            currentChapter = state.chapterContent?.chapter,
            onSelectTestament = viewModel::setPickerTestament,
            onSelectChapter = { bookNum, ch -> viewModel.openChapter(bookNum, ch) },
            onDismiss = viewModel::closePicker
        )
    }

    if (noteDialogOpen && state.hasSelection) {
        NoteEditorDialog(
            referenceLabel = viewModel.selectedReferenceLabel(),
            onDismiss = { noteDialogOpen = false },
            onSave = { title, body ->
                noteDialogOpen = false
                viewModel.saveNoteForSelection(title, body) {
                    onShowMessage("Note saved to Library")
                }
            }
        )
    }
}

@Composable
private fun ChapterReaderContent(
    content: ChapterContent,
    preferences: UserPreferences,
    selectedVerses: Set<Int>,
    highlightedVerse: Int?,
    onToggleVerse: (Int) -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onClearHighlight: () -> Unit
) {
    val glass = SelahTheme.glass
    val listState = rememberLazyListState()
    val readingStyle = remember(
        preferences.readingFont,
        preferences.fontSizeSp,
        preferences.lineSpacingMultiplier
    ) {
        preferences.readingFont.toReadingTextStyle(
            fontSizeSp = preferences.fontSizeSp,
            lineSpacingMultiplier = preferences.lineSpacingMultiplier
        )
    }

    LaunchedEffect(content.book.bookNumber, content.chapter, highlightedVerse) {
        if (highlightedVerse != null) {
            val targetIdx = content.verses.indexOfFirst { it.verse == highlightedVerse }
            if (targetIdx >= 0) {
                listState.animateScrollToItem(targetIdx + 1)
                delay(2400)
                onClearHighlight()
            }
        } else {
            listState.scrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 170.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Serene Chapter Title Header
        item(key = "header-${content.book.bookNumber}-${content.chapter}") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = content.book.testament.displayName.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = content.book.name,
                    style = MaterialTheme.typography.displaySmall,
                    color = glass.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Chapter ${content.chapter}  ·  ${content.translation.code}",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textTertiary
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(glass.borderAccent.copy(alpha = 0.5f))
                )
            }
        }

        // Scripture Verses
        items(content.verses, key = { it.id }) { verse ->
            VerseRow(
                verse = verse,
                readingStyle = readingStyle,
                showVerseNumber = preferences.showVerseNumbers,
                isSelected = verse.verse in selectedVerses,
                isHighlighted = verse.verse == highlightedVerse,
                isBookmarked = verse.verse in content.bookmarkedVerses,
                hasNote = verse.verse in content.notedVerses,
                onClick = { onToggleVerse(verse.verse) }
            )
        }

        // Chapter Footer Navigation
        item(key = "footer-${content.book.bookNumber}-${content.chapter}") {
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassSecondaryButton(
                    text = content.previousTarget?.let { "${it.bookName} ${it.chapter}" } ?: "Start",
                    icon = Icons.Outlined.ChevronLeft,
                    enabled = content.hasPreviousChapter,
                    onClick = onPreviousChapter,
                    modifier = Modifier.weight(1f)
                )
                GlassSecondaryButton(
                    text = content.nextTarget?.let { "${it.bookName} ${it.chapter}" } ?: "End",
                    enabled = content.hasNextChapter,
                    onClick = onNextChapter,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VerseRow(
    verse: Verse,
    readingStyle: androidx.compose.ui.text.TextStyle,
    showVerseNumber: Boolean,
    isSelected: Boolean,
    isHighlighted: Boolean,
    isBookmarked: Boolean,
    hasNote: Boolean,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected -> glass.selectionFill
            isHighlighted -> glass.highlightFill
            else -> Color.Transparent
        },
        label = "verse_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> glass.borderAccent
            isHighlighted -> glass.borderAccent.copy(alpha = 0.6f)
            else -> Color.Transparent
        },
        label = "verse_border"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        if (!verse.heading.isNullOrBlank()) {
            Text(
                text = verse.heading,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.accentSoft,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
            )
        }

        val annotated = remember(verse.text, verse.verse, showVerseNumber, glass.accent, glass.textPrimary) {
            buildAnnotatedString {
                if (showVerseNumber) {
                    pushStyle(
                        SpanStyle(
                            color = glass.accent.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            baselineShift = BaselineShift.Superscript
                        )
                    )
                    append("${verse.verse}")
                    pop()
                    append("  ")
                }
                append(verse.text)
            }
        }

        Text(
            text = annotated,
            style = readingStyle,
            color = glass.textPrimary
        )

        if (isBookmarked || hasNote) {
            Spacer(Modifier.height(5.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isBookmarked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(glass.accent)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Bookmarked",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.accent
                        )
                    }
                }
                if (hasNote) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = glass.textTertiary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "Note",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTypographyControl(
    fontSizeSp: Float,
    lineSpacing: Float,
    onFontSizeChange: (Float) -> Unit,
    onLineSpacingChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = SelahTheme.glass
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = GlassElevation.ELEVATED,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Text Size",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassIconButton(
                        icon = Icons.Outlined.Remove,
                        contentDescription = "Smaller text",
                        onClick = { onFontSizeChange((fontSizeSp - 1f).coerceAtLeast(14f)) },
                        size = 32.dp
                    )
                    Text(
                        text = "${fontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.accent
                    )
                    GlassIconButton(
                        icon = Icons.Outlined.Add,
                        contentDescription = "Larger text",
                        onClick = { onFontSizeChange((fontSizeSp + 1f).coerceAtMost(30f)) },
                        size = 32.dp
                    )
                }
            }

            Slider(
                value = fontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 14f..30f,
                colors = SliderDefaults.colors(
                    thumbColor = glass.accent,
                    activeTrackColor = glass.accent,
                    inactiveTrackColor = glass.borderTop.copy(alpha = 0.25f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Line Spacing",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
                Text(
                    text = String.format("%.2fx", lineSpacing),
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent
                )
            }
            Slider(
                value = lineSpacing,
                onValueChange = onLineSpacingChange,
                valueRange = 1.25f..2.05f,
                colors = SliderDefaults.colors(
                    thumbColor = glass.accent,
                    activeTrackColor = glass.accent,
                    inactiveTrackColor = glass.borderTop.copy(alpha = 0.25f)
                )
            )
        }
    }
}

@Composable
private fun VerseSelectionBar(
    selectedCount: Int,
    referenceLabel: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onBookmark: () -> Unit,
    onNote: () -> Unit,
    onClear: () -> Unit
) {
    val glass = SelahTheme.glass
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        elevation = GlassElevation.ELEVATED,
        accented = true,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$referenceLabel  ($selectedCount selected)",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear selection",
                    tint = glass.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onClear)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SelectionActionButton(Icons.Outlined.ContentCopy, "Copy", onCopy)
                SelectionActionButton(Icons.Outlined.Share, "Share", onShare)
                SelectionActionButton(Icons.Outlined.BookmarkBorder, "Bookmark", onBookmark)
                SelectionActionButton(Icons.Outlined.EditNote, "Note", onNote)
            }
        }
    }
}

@Composable
private fun SelectionActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = glass.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary
        )
    }
}
