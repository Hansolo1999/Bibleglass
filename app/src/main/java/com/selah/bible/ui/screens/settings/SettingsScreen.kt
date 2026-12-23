package com.selah.bible.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.selah.bible.BuildConfig
import com.selah.bible.domain.model.AppThemeMode
import com.selah.bible.domain.model.ReadingFont
import com.selah.bible.domain.model.Translation
import com.selah.bible.ui.components.GlassConfirmDialog
import com.selah.bible.ui.components.GlassElevation
import com.selah.bible.ui.components.GlassIconButton
import com.selah.bible.ui.components.GlassPrimaryButton
import com.selah.bible.ui.components.GlassSectionLabel
import com.selah.bible.ui.components.GlassSegmentedControl
import com.selah.bible.ui.components.GlassSurface
import com.selah.bible.ui.theme.SelahTheme
import com.selah.bible.ui.theme.toReadingTextStyle

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val glass = SelahTheme.glass

    var translationToDelete by remember { mutableStateOf<Translation?>(null) }
    var confirmResetOpen by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importTranslation(uri, onShowMessage)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PREFERENCES",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displaySmall,
                    color = glass.textPrimary
                )
            }
        }

        // Live Typography Preview (Non-scripture sample prose)
        item {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                elevation = GlassElevation.STRONG,
                accented = true,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "READING PREVIEW",
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.accent
                        )
                        Text(
                            text = "${prefs.readingFont.displayName} · ${prefs.fontSizeSp.toInt()} sp",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary
                        )
                    }
                    Text(
                        text = "Quiet typography invites the mind to slow down. Adjust size, spacing, and typeface until every line feels effortless to read.",
                        style = prefs.readingFont.toReadingTextStyle(
                            fontSizeSp = prefs.fontSizeSp,
                            lineSpacingMultiplier = prefs.lineSpacingMultiplier
                        ),
                        color = glass.textPrimary
                    )
                }
            }
        }

        // Appearance
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSectionLabel(text = "Appearance")
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = GlassElevation.STANDARD,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary
                        )
                        GlassSegmentedControl(
                            options = listOf("Dark", "Light", "System"),
                            selectedIndex = when (prefs.themeMode) {
                                AppThemeMode.DARK -> 0
                                AppThemeMode.LIGHT -> 1
                                AppThemeMode.SYSTEM -> 2
                            },
                            onOptionSelected = { idx ->
                                val mode = when (idx) {
                                    0 -> AppThemeMode.DARK
                                    1 -> AppThemeMode.LIGHT
                                    else -> AppThemeMode.SYSTEM
                                }
                                viewModel.setThemeMode(mode)
                            }
                        )
                        Text(
                            text = prefs.themeMode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textTertiary
                        )

                        SettingsDivider()

                        SettingsSwitchRow(
                            title = "Ambient Glass Motion",
                            subtitle = "Soft drifting light orbs behind translucent panels",
                            checked = prefs.smoothGlassAnimations,
                            onCheckedChange = viewModel::setSmoothGlassAnimations
                        )
                    }
                }
            }
        }

        // Reading Experience
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSectionLabel(text = "Reading Typography")
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = GlassElevation.STANDARD,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Font family selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Reading Font",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary
                            )
                            ReadingFont.entries.forEach { font ->
                                val selected = prefs.readingFont == font
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) glass.accentContainer else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (selected) glass.borderAccent else glass.borderTop.copy(alpha = 0.16f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { viewModel.setReadingFont(font) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = font.displayName,
                                            style = font.toReadingTextStyle(16f, 1.25f),
                                            color = if (selected) glass.accent else glass.textPrimary
                                        )
                                        Text(
                                            text = font.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glass.textTertiary
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(glass.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Selected",
                                                tint = glass.onAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SettingsDivider()

                        // Font size slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Font Size",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = "${prefs.fontSizeSp.toInt()} sp",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent
                                )
                            }
                            Slider(
                                value = prefs.fontSizeSp,
                                onValueChange = viewModel::setFontSize,
                                valueRange = 14f..30f,
                                colors = SliderDefaults.colors(
                                    thumbColor = glass.accent,
                                    activeTrackColor = glass.accent,
                                    inactiveTrackColor = glass.borderTop.copy(alpha = 0.25f)
                                )
                            )
                        }

                        // Line spacing slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Line Spacing",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary
                                )
                                Text(
                                    text = String.format("%.2fx", prefs.lineSpacingMultiplier),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent
                                )
                            }
                            Slider(
                                value = prefs.lineSpacingMultiplier,
                                onValueChange = viewModel::setLineSpacing,
                                valueRange = 1.25f..2.05f,
                                colors = SliderDefaults.colors(
                                    thumbColor = glass.accent,
                                    activeTrackColor = glass.accent,
                                    inactiveTrackColor = glass.borderTop.copy(alpha = 0.25f)
                                )
                            )
                        }

                        SettingsDivider()

                        SettingsSwitchRow(
                            title = "Show Verse Numbers",
                            subtitle = "Display delicate superscript numerals beside each verse",
                            checked = prefs.showVerseNumbers,
                            onCheckedChange = viewModel::setShowVerseNumbers
                        )

                        SettingsDivider()

                        SettingsSwitchRow(
                            title = "Keep Screen Awake",
                            subtitle = "Prevent dimming while reading long chapters",
                            checked = prefs.keepScreenOn,
                            onCheckedChange = viewModel::setKeepScreenOn
                        )
                    }
                }
            }
        }

        // Offline Translations Import & Management
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSectionLabel(text = "Offline Translations")
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = GlassElevation.STANDARD,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Import your own Bible translation files (.json, .tsv, or .txt) directly into the local Room database for 100% offline reading and search.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )

                        if (state.isImporting) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(glass.accentContainer)
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = glass.accent
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Importing translation offline...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent
                                )
                            }
                        } else {
                            GlassPrimaryButton(
                                text = "Import Translation File",
                                icon = Icons.Outlined.FileUpload,
                                onClick = {
                                    importLauncher.launch(
                                        arrayOf("application/json", "text/tab-separated-values", "text/plain", "*/*")
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        state.lastImportMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.accent
                            )
                        }

                        state.lastImportError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.danger
                            )
                        }

                        if (state.translations.isNotEmpty()) {
                            SettingsDivider()
                            state.translations.forEach { translation ->
                                val isActive = translation.id == prefs.activeTranslationId ||
                                    (prefs.activeTranslationId == null && translation.isDefault)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isActive) glass.accentContainer else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (isActive) glass.borderAccent else glass.borderTop.copy(alpha = 0.16f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            viewModel.selectTranslation(translation.id)
                                            onShowMessage("${translation.name} set active")
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${translation.name} (${translation.code})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isActive) glass.accent else glass.textPrimary
                                        )
                                        Text(
                                            text = "${translation.bookCount} books · ${translation.verseCount} verses · ${translation.language.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textTertiary
                                        )
                                    }
                                    GlassIconButton(
                                        icon = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove translation",
                                        onClick = { translationToDelete = translation },
                                        size = 34.dp,
                                        tint = glass.danger
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "No translations installed yet. Your library stays ready for future imports.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textTertiary
                            )
                        }
                    }
                }
            }
        }

        // Data & Reset
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSectionLabel(text = "Data & Preferences")
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = GlassElevation.STANDARD,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingsActionRow(
                            icon = Icons.Outlined.History,
                            title = "Clear Reading History",
                            subtitle = "Remove recently opened chapters",
                            onClick = {
                                viewModel.clearReadingHistory {
                                    onShowMessage("Reading history cleared")
                                }
                            }
                        )
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Outlined.SearchOff,
                            title = "Clear Recent Searches",
                            subtitle = "Remove saved offline search queries",
                            onClick = {
                                viewModel.clearRecentSearches {
                                    onShowMessage("Recent searches cleared")
                                }
                            }
                        )
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Outlined.RestartAlt,
                            title = "Reset Display Preferences",
                            subtitle = "Restore default theme, font, and spacing",
                            onClick = { confirmResetOpen = true }
                        )
                    }
                }
            }
        }

        // About
        item {
            GlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = GlassElevation.SUBTLE,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Selah Bible",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = glass.textPrimary
                            )
                            Text(
                                text = "100% offline · No tracking · No internet permission",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textTertiary
                            )
                        }
                    }
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textTertiary
                    )
                }
            }
        }
    }

    translationToDelete?.let { target ->
        GlassConfirmDialog(
            title = "Remove ${target.code}?",
            message = "All imported books and verses for \"${target.name}\" will be deleted from this device. Your bookmarks and personal notes remain safely saved.",
            confirmLabel = "Remove",
            destructive = true,
            onDismiss = { translationToDelete = null },
            onConfirm = {
                viewModel.deleteTranslation(target.id) {
                    onShowMessage("${target.name} removed")
                }
                translationToDelete = null
            }
        )
    }

    if (confirmResetOpen) {
        GlassConfirmDialog(
            title = "Reset Preferences?",
            message = "Theme, reading font, font size, line spacing, and display toggles will return to their serene defaults.",
            confirmLabel = "Reset",
            onDismiss = { confirmResetOpen = false },
            onConfirm = {
                viewModel.resetDisplayPreferences {
                    onShowMessage("Preferences reset")
                }
                confirmResetOpen = false
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = SelahTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textTertiary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = glass.onAccent,
                checkedTrackColor = glass.accent,
                uncheckedThumbColor = glass.textSecondary,
                uncheckedTrackColor = glass.surfaceStrongTop,
                uncheckedBorderColor = glass.borderTop.copy(alpha = 0.25f)
            )
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val glass = SelahTheme.glass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(glass.surfaceStrongTop)
                .border(1.dp, glass.borderTop.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = glass.textTertiary
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    val glass = SelahTheme.glass
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(glass.divider)
    )
}
