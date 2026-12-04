package com.chinoisfacile.mandarin.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.BackupSnapshot
import com.chinoisfacile.mandarin.data.model.ThemeMode
import com.chinoisfacile.mandarin.domain.time.StudyTimeAggregator
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.onExportLocalBackup(uri)
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.onSelectLocalImportFile(uri)
        }
    }
    val pendingSnackbarText = when (val msg = uiState.snackbarMessage) {
        is SettingsSnackbarMessage.FromRes -> {
            if (msg.formatArg != null) {
                stringResource(msg.resId, msg.formatArg)
            } else {
                stringResource(msg.resId)
            }
        }
        is SettingsSnackbarMessage.Plain -> msg.text
        null -> null
    }

    LaunchedEffect(uiState.snackbarMessage?.id) {
        if (pendingSnackbarText != null) {
            snackbarHostState.showSnackbar(pendingSnackbarText)
        }
    }

    if (uiState.showResetDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissResetDialog,
            title = { Text(text = stringResource(R.string.settings_reset_dialog_title)) },
            text = { Text(text = stringResource(R.string.settings_reset_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = viewModel::onConfirmResetProgress,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(text = stringResource(R.string.settings_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissResetDialog) {
                    Text(text = stringResource(R.string.settings_reset_cancel))
                }
            },
        )
    }

    if (uiState.cloud.authDialog.visible) {
        CloudAuthDialog(
            state = uiState.cloud.authDialog,
            onDismiss = viewModel::onDismissAuthDialog,
            onModeChange = viewModel::onChangeAuthMode,
            onEmailChange = viewModel::onAuthEmailChange,
            onPasswordChange = viewModel::onAuthPasswordChange,
            onSubmit = viewModel::onSubmitAuth,
        )
    }

    uiState.cloud.restorePrompt?.let { prompt ->
        RestoreBackupDialog(
            prompt = prompt,
            onConfirmRestore = viewModel::onConfirmRestorePrompt,
            onDismiss = viewModel::onDismissRestorePrompt,
        )
    }

    if (uiState.cloud.showDeleteCloudDialog) {
        DeleteCloudBackupDialog(
            onConfirmDelete = viewModel::onConfirmDeleteCloudBackup,
            onDismiss = viewModel::onDismissDeleteCloudDialog,
        )
    }

    uiState.localImportPrompt?.let { snapshot ->
        LocalImportConfirmDialog(
            snapshot = snapshot,
            onConfirm = viewModel::onConfirmLocalImport,
            onDismiss = viewModel::onDismissLocalImportPrompt,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "settings_header") {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }

            item(key = "settings_appearance") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.settings_appearance_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_appearance_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val options = listOf(
                            ThemeMode.SYSTEM to R.string.settings_theme_system,
                            ThemeMode.LIGHT to R.string.settings_theme_light,
                            ThemeMode.DARK to R.string.settings_theme_dark,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            options.forEachIndexed { index, (mode, labelRes) ->
                                SegmentedButton(
                                    selected = uiState.themeMode == mode,
                                    onClick = { viewModel.onSelectThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size,
                                    ),
                                ) {
                                    Text(text = stringResource(labelRes))
                                }
                            }
                        }
                    }
                }
            }

            item(key = "settings_learning_audio") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.stats_settings_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SettingsSwitchRow(
                            title = stringResource(R.string.stats_pinyin_default_title),
                            description = stringResource(R.string.stats_pinyin_default_desc),
                            checked = uiState.showPinyinByDefault,
                            onCheckedChange = viewModel::onToggleShowPinyinByDefault,
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            thickness = 0.75.dp,
                            color = MandarinTheme.extendedColors.cardBorder.copy(alpha = 0.65f),
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_tone_colors_title),
                            description = stringResource(R.string.settings_tone_colors_desc),
                            checked = uiState.toneColorsEnabled,
                            onCheckedChange = viewModel::onToggleToneColors,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ToneColorLegend()
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            thickness = 0.75.dp,
                            color = MandarinTheme.extendedColors.cardBorder.copy(alpha = 0.65f),
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.stats_sound_effects_title),
                            description = stringResource(R.string.stats_sound_effects_desc),
                            checked = uiState.soundEffectsEnabled,
                            onCheckedChange = viewModel::onToggleSoundEffects,
                        )
                    }
                }
            }

            if (uiState.cloud.isConfigured) {
                item(key = "settings_cloud_backup") {
                    CloudBackupCard(
                        cloud = uiState.cloud,
                        onOpenAuthDialog = viewModel::onOpenAuthDialog,
                        onSyncNow = viewModel::onSyncNow,
                        onRestoreFromCloud = viewModel::onRequestRestoreFromCloud,
                        onSignOut = viewModel::onSignOut,
                        onDeleteCloudBackup = viewModel::onRequestDeleteCloudBackup,
                    )
                }
            }

            item(key = "settings_data") {
                val localBusy = uiState.isExportingLocal || uiState.isImportingLocal
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.settings_data_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.settings_local_backup_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    val defaultName = "easymandarin-backup-${LocalDate.now()}.json"
                                    exportLauncher.launch(defaultName)
                                },
                                enabled = !localBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            ) {
                                if (uiState.isExportingLocal) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.FileUpload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (uiState.isExportingLocal) {
                                            R.string.settings_exporting
                                        } else {
                                            R.string.settings_export_button
                                        },
                                    ),
                                    maxLines = 1,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                enabled = !localBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                            ) {
                                if (uiState.isImportingLocal) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.FileDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (uiState.isImportingLocal) {
                                            R.string.settings_importing
                                        } else {
                                            R.string.settings_import_button
                                        },
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            thickness = 0.75.dp,
                            color = MandarinTheme.extendedColors.cardBorder.copy(alpha = 0.65f),
                        )

                        Text(
                            text = stringResource(R.string.settings_reset_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = viewModel::onRequestResetProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = stringResource(R.string.settings_reset_button))
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToneColorLegend() {
    val extended = MandarinTheme.extendedColors
    val legendItems = listOf(
        1 to R.string.settings_tone_legend_1,
        2 to R.string.settings_tone_legend_2,
        3 to R.string.settings_tone_legend_3,
        4 to R.string.settings_tone_legend_4,
        5 to R.string.settings_tone_legend_5,
    )

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        legendItems.forEach { (tone, labelRes) ->
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Text(
                    text = stringResource(labelRes),
                    style = EditorialTextStyles.Badge,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.toneColor(tone),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun LocalImportConfirmDialog(
    snapshot: BackupSnapshot,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val dateLabel = remember(snapshot.updatedAtEpochMillis) {
        snapshot.updatedAtEpochMillis.takeIf { it > 0L }?.let { millis ->
            Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .format(LOCAL_BACKUP_DATE_FORMATTER)
        }
    } ?: stringResource(R.string.settings_import_dialog_date_unknown)

    val totalStudySeconds = remember(snapshot.dailyStudyTime) {
        snapshot.dailyStudyTime.sumOf { it.durationSeconds.coerceAtLeast(0L) }
    }
    val formattedStudyTime = remember(totalStudySeconds) {
        StudyTimeAggregator.formatDuration(totalStudySeconds)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_import_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.settings_import_dialog_message),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_import_dialog_date, dateLabel),
                            style = EditorialTextStyles.Counter,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(
                                R.string.settings_import_dialog_stats,
                                snapshot.wordProgress.size,
                                snapshot.userStats.sessionsCompleted,
                                formattedStudyTime,
                            ),
                            style = EditorialTextStyles.Badge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(text = stringResource(R.string.settings_import_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_reset_cancel))
            }
        },
    )
}

private val LOCAL_BACKUP_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)
