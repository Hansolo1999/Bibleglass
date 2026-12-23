package com.selah.bible.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.selah.bible.ui.theme.SelahTheme

@Composable
fun NoteEditorDialog(
    referenceLabel: String,
    initialTitle: String = "",
    initialContent: String = "",
    isEditing: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val glass = SelahTheme.glass
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var content by remember(initialContent) { mutableStateOf(initialContent) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = GlassElevation.ELEVATED,
            accented = true,
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEditing) "Edit Note" else "New Reflection Note",
                            style = MaterialTheme.typography.headlineMedium,
                            color = glass.textPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = referenceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent
                        )
                    }
                    GlassIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = "Close",
                        onClick = onDismiss,
                        size = 38.dp
                    )
                }

                Spacer(Modifier.height(18.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = glass.borderAccent,
                    unfocusedBorderColor = glass.borderTop.copy(alpha = 0.25f),
                    focusedTextColor = glass.textPrimary,
                    unfocusedTextColor = glass.textPrimary,
                    focusedPlaceholderColor = glass.textTertiary,
                    unfocusedPlaceholderColor = glass.textTertiary,
                    cursorColor = glass.accent,
                    focusedContainerColor = if (glass.isDark) Color(0x18FFFFFF) else Color(0x99FFFFFF),
                    unfocusedContainerColor = if (glass.isDark) Color(0x10FFFFFF) else Color(0x66FFFFFF)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Title (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("Write your thoughts, prayers, or study observations...") },
                    minLines = 5,
                    maxLines = 9,
                    shape = RoundedCornerShape(18.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditing && onDelete != null) {
                        GlassIconButton(
                            icon = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete note",
                            onClick = onDelete,
                            size = 48.dp,
                            tint = glass.danger
                        )
                    }
                    GlassSecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    GlassPrimaryButton(
                        text = "Save Note",
                        enabled = content.isNotBlank(),
                        onClick = { onSave(title.trim(), content.trim()) },
                        modifier = Modifier.weight(1.25f)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    destructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val glass = SelahTheme.glass

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(26.dp),
            elevation = GlassElevation.ELEVATED,
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    if (destructive) {
                        GlassSecondaryButton(
                            text = confirmLabel,
                            destructive = true,
                            onClick = onConfirm,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(glass.dangerContainer)
                                .border(1.dp, glass.danger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        )
                    } else {
                        GlassPrimaryButton(
                            text = confirmLabel,
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
