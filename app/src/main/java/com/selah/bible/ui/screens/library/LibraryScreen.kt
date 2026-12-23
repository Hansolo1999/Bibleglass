package com.selah.bible.ui.screens.library

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.selah.bible.domain.model.BookmarkItem
import com.selah.bible.domain.model.NoteItem
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.ui.components.GlassConfirmDialog
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassEmptyState
import com.selah.bible.ui.components.GlassIconButton
import com.selah.bible.ui.components.GlassSegmentedControl
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.components.NoteEditorDialog
import com.selah.bible.ui.theme.SelahTheme
import com.selah.bible.ui.theme.toReadingTextStyle
import java.text.DateFormat
import java.util.Date

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    readingFont: ReadingFont,
    onOpenReference: (bookNumber: Int, chapter: Int, verse: Int) -> Unit,
    onOpenBible: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val glass = SelahTheme.glass
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var pendingDeleteNoteId by remember { mutableStateOf<Long?>(null) }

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
            Column {
                Text(
                    text = "PERSONAL SANCTUARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall,
                    color = glass.textPrimary
                )
            }

            GlassSegmentedControl(
                options = listOf(
                    "Bookmarks (${state.bookmarks.size})",
                    "Notes (${state.notes.size})"
                ),
                selectedIndex = state.selectedTab.ordinal,
                onOptionSelected = { idx ->
                    viewModel.selectTab(LibraryTab.entries[idx])
                }
            )

            if (state.bookmarks.isNotEmpty() || state.notes.isNotEmpty() || state.filterQuery.isNotEmpty()) {
                OutlinedTextField(
                    value = state.filterQuery,
                    onValueChange = viewModel::updateFilterQuery,
                    placeholder = { Text("Filter saved items...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = glass.textTertiary
                        )
                    },
                    trailingIcon = if (state.filterQuery.isNotEmpty()) {
                        {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear",
                                tint = glass.textTertiary,
                                modifier = Modifier.clickable { viewModel.updateFilterQuery("") }
                            )
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = glass.borderAccent,
                        unfocusedBorderColor = glass.borderTop.copy(alpha = 0.25f),
                        focusedTextColor = glass.textPrimary,
                        unfocusedTextColor = glass.textPrimary,
                        focusedPlaceholderColor = glass.textTertiary,
                        unfocusedPlaceholderColor = glass.textTertiary,
                        cursorColor = glass.accent,
                        focusedContainerColor = if (glass.isDark) Color(0x18FFFFFF) else Color(0xAAFFFFFF),
                        unfocusedContainerColor = if (glass.isDark) Color(0x10FFFFFF) else Color(0x68FFFFFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        AnimatedContent(
            targetState = state.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "library_tab"
        ) { tab ->
            when (tab) {
                LibraryTab.BOOKMARKS -> {
                    if (state.bookmarks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassEmptyState(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = "No Bookmarks Yet",
                                description = "Tap any verse while reading to bookmark passages you want to return to peacefully.",
                                primaryActionLabel = "Open Bible",
                                onPrimaryAction = onOpenBible
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 124.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.bookmarks, key = { it.id }) { bookmark ->
                                BookmarkCard(
                                    item = bookmark,
                                    readingFont = readingFont,
                                    onOpen = { onOpenReference(bookmark.bookNumber, bookmark.chapter, bookmark.verse) },
                                    onCopy = {
                                        val body = bookmark.versePreview?.let { "\"$it\"\n— " } ?: ""
                                        clipboard.setText(AnnotatedString("$body${bookmark.referenceLabel} (${bookmark.translationCode})"))
                                        onShowMessage("Bookmark copied")
                                    },
                                    onShare = {
                                        val body = bookmark.versePreview?.let { "\"$it\"\n— " } ?: ""
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "$body${bookmark.referenceLabel} (${bookmark.translationCode})")
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share bookmark"))
                                    },
                                    onDelete = {
                                        viewModel.deleteBookmark(bookmark.id)
                                        onShowMessage("Bookmark removed")
                                    }
                                )
                            }
                        }
                    }
                }

                LibraryTab.NOTES -> {
                    if (state.notes.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassEmptyState(
                                icon = Icons.Outlined.EditNote,
                                title = "No Notes Yet",
                                description = "Select a verse or range while reading to write a personal reflection or study note linked to it.",
                                primaryActionLabel = "Open Bible",
                                onPrimaryAction = onOpenBible
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 124.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.notes, key = { it.id }) { note ->
                                NoteCard(
                                    item = note,
                                    onEdit = { viewModel.startEditingNote(note) },
                                    onOpenReference = { onOpenReference(note.bookNumber, note.chapter, note.verse) },
                                    onDelete = { pendingDeleteNoteId = note.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    state.editingNote?.let { editing ->
        NoteEditorDialog(
            referenceLabel = editing.referenceLabel,
            initialTitle = editing.title,
            initialContent = editing.content,
            isEditing = true,
            onDismiss = viewModel::dismissNoteEditor,
            onSave = { title, content ->
                viewModel.saveEditedNote(title, content)
                onShowMessage("Note updated")
            },
            onDelete = {
                pendingDeleteNoteId = editing.id
            }
        )
    }

    pendingDeleteNoteId?.let { idToDelete ->
        GlassConfirmDialog(
            title = "Delete Note?",
            message = "This reflection note will be permanently removed from your offline library.",
            confirmLabel = "Delete",
            destructive = true,
            onDismiss = { pendingDeleteNoteId = null },
            onConfirm = {
                viewModel.deleteNote(idToDelete)
                pendingDeleteNoteId = null
                onShowMessage("Note deleted")
            }
        )
    }
}

@Composable
private fun BookmarkCard(
    item: BookmarkItem,
    readingFont: ReadingFont,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val glass = SelahTheme.glass
    val dateText = remember(item.createdAt) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(item.createdAt))
    }

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = GlassElevation.STANDARD,
        contentPadding = PaddingValues(16.dp),
        onClick = onOpen
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        text = item.referenceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.accent
                    )
                    Text(
                        text = item.translationCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textTertiary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(glass.surfaceStrongTop)
                            .border(1.dp, glass.borderTop.copy(alpha = 0.25f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
            }

            if (!item.versePreview.isNullOrBlank()) {
                Text(
                    text = item.versePreview,
                    style = readingFont.toReadingTextStyle(fontSizeSp = 15.5f, lineSpacingMultiplier = 1.5f),
                    color = glass.textPrimary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy",
                    onClick = onCopy,
                    size = 34.dp
                )
                Spacer(Modifier.width(8.dp))
                GlassIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share",
                    onClick = onShare,
                    size = 34.dp
                )
                Spacer(Modifier.width(8.dp))
                GlassIconButton(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete bookmark",
                    onClick = onDelete,
                    size = 34.dp,
                    tint = glass.danger
                )
            }
        }
    }
}

@Composable
private fun NoteCard(
    item: NoteItem,
    onEdit: () -> Unit,
    onOpenReference: () -> Unit,
    onDelete: () -> Unit
) {
    val glass = SelahTheme.glass
    val dateText = remember(item.updatedAt) {
        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(item.updatedAt))
    }

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = GlassElevation.STANDARD,
        contentPadding = PaddingValues(16.dp),
        onClick = onEdit
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onOpenReference)
                ) {
                    Text(
                        text = item.referenceLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.accent
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = "Open verse",
                        tint = glass.accent,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textTertiary
                )
            }

            if (item.title.isNotBlank()) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary
                )
            }

            Text(
                text = item.content,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                GlassIconButton(
                    icon = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete note",
                    onClick = onDelete,
                    size = 34.dp,
                    tint = glass.danger
                )
            }
        }
    }
}
