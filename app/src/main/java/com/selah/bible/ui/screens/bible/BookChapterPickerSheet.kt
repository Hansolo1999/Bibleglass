package com.selah.bible.ui.screens.bible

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.selah.bible.domain.model.Book
import com.selah.bible.domain.model.Testament
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassIconButton
import com.selah.bible.ui.components.GlassSegmentedControl
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.theme.SelahTheme

@Composable
fun BookChapterPickerSheet(
    books: List<Book>,
    selectedTestament: Testament,
    currentBookNumber: Int?,
    currentChapter: Int?,
    onSelectTestament: (Testament) -> Unit,
    onSelectChapter: (bookNumber: Int, chapter: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = SelahTheme.glass
    var chosenBook by remember { mutableStateOf<Book?>(null) }
    var filterQuery by remember { mutableStateOf("") }

    val availableTestaments = remember(books) {
        buildList {
            if (books.any { it.testament == Testament.OLD }) add(Testament.OLD)
            if (books.any { it.testament == Testament.NEW }) add(Testament.NEW)
            if (books.any { it.testament == Testament.OTHER }) add(Testament.OTHER)
        }.ifEmpty { listOf(Testament.OLD, Testament.NEW) }
    }

    val effectiveTestament = if (selectedTestament in availableTestaments) {
        selectedTestament
    } else {
        availableTestaments.first()
    }

    val filteredBooks = remember(books, effectiveTestament, filterQuery) {
        val byQuery = if (filterQuery.isNotBlank()) {
            books.filter {
                it.name.contains(filterQuery.trim(), ignoreCase = true) ||
                    it.shortName.contains(filterQuery.trim(), ignoreCase = true)
            }
        } else {
            books.filter { it.testament == effectiveTestament }
        }
        byQuery.sortedBy { it.bookNumber }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(30.dp),
            elevation = GlassElevation.ELEVATED,
            accented = true,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (chosenBook != null) {
                            GlassIconButton(
                                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to books",
                                onClick = { chosenBook = null },
                                size = 38.dp
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Column {
                            Text(
                                text = chosenBook?.name ?: "Select Book",
                                style = MaterialTheme.typography.headlineMedium,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (chosenBook != null) {
                                    "${chosenBook!!.chapterCount} chapters"
                                } else {
                                    "${filteredBooks.size} books available offline"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textTertiary
                            )
                        }
                    }

                    GlassIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = "Close picker",
                        onClick = onDismiss,
                        size = 38.dp
                    )
                }

                Spacer(Modifier.height(14.dp))

                AnimatedContent(
                    targetState = chosenBook,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "picker_content"
                ) { book ->
                    if (book == null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Search books
                            OutlinedTextField(
                                value = filterQuery,
                                onValueChange = { filterQuery = it },
                                placeholder = { Text("Filter books...") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = glass.textTertiary
                                    )
                                },
                                trailingIcon = if (filterQuery.isNotEmpty()) {
                                    {
                                        Icon(
                                            Icons.Outlined.Close,
                                            contentDescription = "Clear",
                                            tint = glass.textTertiary,
                                            modifier = Modifier.clickable { filterQuery = "" }
                                        )
                                    }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = glass.borderAccent,
                                    unfocusedBorderColor = glass.borderTop.copy(alpha = 0.25f),
                                    focusedTextColor = glass.textPrimary,
                                    unfocusedTextColor = glass.textPrimary,
                                    focusedPlaceholderColor = glass.textTertiary,
                                    unfocusedPlaceholderColor = glass.textTertiary,
                                    cursorColor = glass.accent,
                                    focusedContainerColor = if (glass.isDark) Color(0x16FFFFFF) else Color(0x88FFFFFF),
                                    unfocusedContainerColor = if (glass.isDark) Color(0x0EFFFFFF) else Color(0x55FFFFFF)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (filterQuery.isBlank() && availableTestaments.size > 1) {
                                Spacer(Modifier.height(12.dp))
                                GlassSegmentedControl(
                                    options = availableTestaments.map {
                                        when (it) {
                                            Testament.OLD -> "Old Testament"
                                            Testament.NEW -> "New Testament"
                                            Testament.OTHER -> "Other"
                                        }
                                    },
                                    selectedIndex = availableTestaments.indexOf(effectiveTestament).coerceAtLeast(0),
                                    onOptionSelected = { idx ->
                                        onSelectTestament(availableTestaments[idx])
                                    }
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 12.dp)
                            ) {
                                items(filteredBooks, key = { it.id }) { item ->
                                    val isCurrent = item.bookNumber == currentBookNumber
                                    GlassSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = if (isCurrent) GlassElevation.STRONG else GlassElevation.SUBTLE,
                                        accented = isCurrent,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                        onClick = { chosenBook = item }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium
                                                    ),
                                                    color = if (isCurrent) glass.accent else glass.textPrimary
                                                )
                                                Text(
                                                    text = "${item.chapterCount} chapters",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = glass.textTertiary
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Outlined.ChevronRight,
                                                contentDescription = null,
                                                tint = if (isCurrent) glass.accent else glass.textTertiary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val chapters = (1..book.chapterCount.coerceAtLeast(1)).toList()
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 58.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp)
                        ) {
                            items(chapters) { ch ->
                                val isCurrent = book.bookNumber == currentBookNumber && ch == currentChapter
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isCurrent) glass.accentContainer else glass.surfaceFillTop
                                        )
                                        .border(
                                            1.dp,
                                            if (isCurrent) glass.borderAccent else glass.borderTop.copy(alpha = 0.25f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { onSelectChapter(book.bookNumber, ch) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isCurrent) glass.accent else glass.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
