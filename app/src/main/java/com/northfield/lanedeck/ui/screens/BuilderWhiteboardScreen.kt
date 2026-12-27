package com.northfield.lanedeck.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.R
import com.northfield.lanedeck.ai.WhiteboardScannerService
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutBlockInput
import com.northfield.lanedeck.domain.WorkoutPresetType
import com.northfield.lanedeck.ui.LaneDeckUiState
import com.northfield.lanedeck.ui.theme.TabularMetricStyle

@Composable
fun BuilderWhiteboardScreen(
    state: LaneDeckUiState,
    onCreatePreset: (WorkoutPresetType) -> Unit,
    onAddBlock: (WorkoutBlockInput) -> Unit,
    onRemoveBlock: (String) -> Unit,
    onActivateDeck: (String) -> Unit,
    onScanWhiteboard: (String, Bitmap?) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: (String) -> Unit,
    onExportPdf: () -> Unit,
    onDismissExport: () -> Unit,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.builder_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        WhiteboardScannerCard(
            isPro = state.billing.isPro,
            isScanning = state.isScanningWhiteboard,
            lastSource = state.lastWhiteboardSource,
            onScanWhiteboard = onScanWhiteboard,
            onOpenPro = onOpenPro,
        )

        PresetAndBlockEditorCard(
            state = state,
            onCreatePreset = onCreatePreset,
            onAddBlock = onAddBlock,
            onRemoveBlock = onRemoveBlock,
            onActivateDeck = onActivateDeck,
        )

        ExportBackupCard(
            isPro = state.billing.isPro,
            onExportCsv = onExportCsv,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onExportPdf = onExportPdf,
            onOpenPro = onOpenPro,
        )
        Spacer(modifier = Modifier.height(72.dp))
    }

    ExportPreviewDialogs(state = state, onDismiss = onDismissExport)
}

@Composable
private fun WhiteboardScannerCard(
    isPro: Boolean,
    isScanning: Boolean,
    lastSource: String?,
    onScanWhiteboard: (String, Bitmap?) -> Unit,
    onOpenPro: () -> Unit,
) {
    val context = LocalContext.current
    var boardNotes by rememberSaveable { mutableStateOf(WhiteboardScannerService.DEFAULT_SAMPLE_WHITEBOARD) }
    var pickedUriString by rememberSaveable { mutableStateOf<String?>(null) }
    val pickedBitmap = remember(pickedUriString) {
        pickedUriString?.let { decodeWhiteboardBitmap(context, it) }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            pickedUriString = uri.toString()
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = stringResource(R.string.whiteboard_ocr_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = stringResource(
                    if (isPro) R.string.whiteboard_ocr_desc_pro else R.string.whiteboard_ocr_desc_free,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = boardNotes,
                onValueChange = { boardNotes = it },
                label = { Text(stringResource(R.string.whiteboard_notes_label)) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("input_whiteboard_notes"),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text(
                        stringResource(
                            if (pickedBitmap != null) R.string.btn_photo_attached else R.string.btn_pick_photo,
                        ),
                    )
                }
                Button(
                    onClick = { if (isPro) onScanWhiteboard(boardNotes, pickedBitmap) else onOpenPro() },
                    enabled = !isScanning,
                    modifier = Modifier.weight(1.2f).heightIn(min = 48.dp).testTag("btn_scan_whiteboard"),
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    } else {
                        Text(
                            stringResource(
                                if (isPro) R.string.btn_import_to_deck else R.string.btn_unlock_pro_scan,
                            ),
                        )
                    }
                }
            }
            lastSource?.let { src ->
                Text(
                    text = stringResource(R.string.whiteboard_last_source_format, src),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.testTag("txt_whiteboard_source"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetAndBlockEditorCard(
    state: LaneDeckUiState,
    onCreatePreset: (WorkoutPresetType) -> Unit,
    onAddBlock: (WorkoutBlockInput) -> Unit,
    onRemoveBlock: (String) -> Unit,
    onActivateDeck: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.quick_presets_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    WorkoutPresetType.CSS_THRESHOLD,
                    WorkoutPresetType.PYRAMID,
                    WorkoutPresetType.LADDER,
                ).forEach { preset ->
                    OutlinedButton(
                        onClick = { onCreatePreset(preset) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_preset_${preset.name.lowercase()}"),
                    ) {
                        Text(preset.label)
                    }
                }
            }
            if (state.decks.size > 1) {
                Text(stringResource(R.string.saved_decks_title), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.decks.take(6).forEach { deck ->
                        FilterChip(
                            selected = deck.id == state.activeDeck?.id,
                            onClick = { onActivateDeck(deck.id) },
                            label = { Text(deck.title.take(22)) },
                        )
                    }
                }
            }
            BlockBuilderInputs(onAddBlock = onAddBlock)
            ActiveBlockList(
                blocks = state.activeDeck?.blocks.orEmpty(),
                onRemoveBlock = onRemoveBlock,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlockBuilderInputs(onAddBlock: (WorkoutBlockInput) -> Unit) {
    var repsText by rememberSaveable { mutableStateOf("4") }
    var distText by rememberSaveable { mutableStateOf("100") }
    var restText by rememberSaveable { mutableStateOf("10") }
    var noteText by rememberSaveable { mutableStateOf("") }
    var zoneIndex by rememberSaveable { mutableStateOf(TrainingZone.CSS_THRESHOLD.ordinal) }

    Text(
        stringResource(R.string.add_block_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = repsText,
            onValueChange = { repsText = it },
            label = { Text(stringResource(R.string.label_reps)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = distText,
            onValueChange = { distText = it },
            label = { Text(stringResource(R.string.label_dist)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = restText,
            onValueChange = { restText = it },
            label = { Text(stringResource(R.string.label_rest_s)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TrainingZone.entries.forEach { z ->
            FilterChip(
                selected = zoneIndex == z.ordinal,
                onClick = { zoneIndex = z.ordinal },
                label = { Text(z.label) },
            )
        }
    }
    OutlinedTextField(
        value = noteText,
        onValueChange = { noteText = it },
        label = { Text(stringResource(R.string.label_coach_cue)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = {
            onAddBlock(
                WorkoutBlockInput(
                    reps = repsText.toIntOrNull() ?: 4,
                    distance = distText.toIntOrNull() ?: 100,
                    stroke = SwimStroke.FREESTYLE,
                    zone = TrainingZone.entries[zoneIndex],
                    restSeconds = restText.toIntOrNull() ?: 10,
                    note = noteText,
                ),
            )
            noteText = ""
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_add_block"),
    ) {
        Icon(Icons.Default.Add, contentDescription = null)
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text(stringResource(R.string.btn_append_block))
    }
}

@Composable
private fun ActiveBlockList(
    blocks: List<WorkoutBlock>,
    onRemoveBlock: (String) -> Unit,
) {
    blocks.forEach { block ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val sendOff = SwimPhysicsEngine.formatTimeMMSS(block.sendOffSeconds)
            Text(
                text = "${block.reps}×${block.distancePerRep} · ${block.zone.label} @ $sendOff",
                style = TabularMetricStyle,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onRemoveBlock(block.id) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_remove_block))
            }
        }
    }
}

@Composable
private fun ExportBackupCard(
    isPro: Boolean,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: (String) -> Unit,
    onExportPdf: () -> Unit,
    onOpenPro: () -> Unit,
) {
    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var importPayload by rememberSaveable { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.exports_card_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_export_csv"),
                ) {
                    Text(stringResource(R.string.btn_csv))
                }
                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.btn_json))
                }
                OutlinedButton(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.btn_import))
                }
            }
            Button(
                onClick = { if (isPro) onExportPdf() else onOpenPro() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(
                    stringResource(
                        if (isPro) R.string.btn_export_pdf_pro else R.string.btn_export_pdf_free,
                    ),
                )
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(stringResource(R.string.dialog_import_title)) },
            text = {
                OutlinedTextField(
                    value = importPayload,
                    onValueChange = { importPayload = it },
                    label = { Text(stringResource(R.string.dialog_import_label)) },
                    minLines = 4,
                    maxLines = 8,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onImportJson(importPayload)
                        importPayload = ""
                        showImportDialog = false
                    },
                ) { Text(stringResource(R.string.btn_import)) }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun ExportPreviewDialogs(state: LaneDeckUiState, onDismiss: () -> Unit) {
    val bodyText = state.exportedCsvText
        ?: state.exportedJsonText
        ?: state.exportedPdfFile?.let { stringResource(R.string.export_pdf_saved_format, it.absolutePath) }
    if (bodyText != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.dialog_export_ready_title)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(bodyText.take(1500), style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) } },
        )
    }
}

private fun decodeWhiteboardBitmap(context: android.content.Context, uriText: String): Bitmap? {
    val uri = android.net.Uri.parse(uriText)
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }.getOrNull()
}
