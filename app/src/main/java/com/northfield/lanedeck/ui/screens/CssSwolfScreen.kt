package com.northfield.lanedeck.ui.screens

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.R
import com.northfield.lanedeck.domain.CssResult
import com.northfield.lanedeck.domain.CssTestInput
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.SwolfResult
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.ui.LaneDeckUiState
import com.northfield.lanedeck.ui.theme.TabularMetricStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CssSwolfScreen(
    state: LaneDeckUiState,
    onCalculateCss: (CssTestInput) -> CssResult?,
    onCalculateSwolf: (SwimStroke, PoolCourse, String, String) -> SwolfResult?,
    onDeleteCss: (String) -> Unit,
    onDeleteSwolf: (String) -> Unit,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedStrokeName by rememberSaveable { mutableStateOf(SwimStroke.FREESTYLE.name) }
    val selectedStroke = SwimStroke.entries.firstOrNull { it.name == selectedStrokeName }
        ?: SwimStroke.FREESTYLE
    val course = state.settings.selectedCourse

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.css_swolf_lab_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SwimStroke.entries.forEach { stroke ->
                val locked = !state.billing.isPro && stroke != SwimStroke.FREESTYLE
                FilterChip(
                    selected = selectedStroke == stroke,
                    onClick = {
                        if (locked) onOpenPro() else selectedStrokeName = stroke.name
                    },
                    label = { Text(stroke.label) },
                    trailingIcon = if (locked) {
                        {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = stringResource(R.string.cd_pro_feature),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }

        CssCalculatorCard(
            selectedStroke = selectedStroke,
            course = course,
            latestCssPace100 = state.latestCssPace100,
            onCalculateCss = onCalculateCss,
        )

        SwolfCalculatorCard(
            selectedStroke = selectedStroke,
            course = course,
            onCalculateSwolf = onCalculateSwolf,
        )

        ProStrokeMatrixCard(state = state, onOpenPro = onOpenPro)

        if (state.cssTests.isNotEmpty() || state.swolfLogs.isNotEmpty()) {
            RecentTelemetryCard(
                state = state,
                onDeleteCss = onDeleteCss,
                onDeleteSwolf = onDeleteSwolf,
            )
        }
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun CssCalculatorCard(
    selectedStroke: SwimStroke,
    course: PoolCourse,
    latestCssPace100: Int,
    onCalculateCss: (CssTestInput) -> CssResult?,
) {
    var t400Input by rememberSaveable { mutableStateOf("6:08") }
    var t200Input by rememberSaveable { mutableStateOf("2:54") }
    var lastCssPreview by rememberSaveable { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.css_card_title_format, course.unitLabel, course.unitLabel),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = t400Input,
                    onValueChange = { t400Input = it },
                    label = { Text(stringResource(R.string.css_400_label_format, course.unitLabel)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("input_t400"),
                )
                OutlinedTextField(
                    value = t200Input,
                    onValueChange = { t200Input = it },
                    label = { Text(stringResource(R.string.css_200_label_format, course.unitLabel)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("input_t200"),
                )
            }
            Button(
                onClick = {
                    val dLong = if (course == PoolCourse.SC_25Y) course.lengthMeters * 16.0 else 400.0
                    val dShort = if (course == PoolCourse.SC_25Y) course.lengthMeters * 8.0 else 200.0
                    val res = onCalculateCss(
                        CssTestInput(selectedStroke, course, dLong, t400Input, dShort, t200Input),
                    )
                    if (res != null) {
                        val mps = "%.2f".format(res.cssMetersPerSecond)
                        lastCssPreview = "${res.formattedPace100} / 100${course.unitLabel} ($mps m/s)"
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_calculate_css"),
            ) {
                Text(stringResource(R.string.btn_compute_save_css))
            }

            val fallbackCss = "${SwimPhysicsEngine.formatTimeMMSS(latestCssPace100)} / 100${course.unitLabel}"
            Text(
                text = stringResource(R.string.css_current_format, lastCssPreview ?: fallbackCss),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("txt_css_result"),
            )
            HorizontalDivider()
            TrainingZone.entries.forEach { zone ->
                val pace = (latestCssPace100 + zone.offsetSecondsPer100).coerceAtLeast(20)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = zone.label,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${SwimPhysicsEngine.formatTimeMMSS(pace)} / 100${course.unitLabel}",
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwolfCalculatorCard(
    selectedStroke: SwimStroke,
    course: PoolCourse,
    onCalculateSwolf: (SwimStroke, PoolCourse, String, String) -> SwolfResult?,
) {
    var strokesInput by rememberSaveable { mutableStateOf("16") }
    var secondsInput by rememberSaveable { mutableStateOf("21") }
    var lastSwolfPreview by rememberSaveable { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.swolf_card_title_format, course.shortLabel),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = strokesInput,
                    onValueChange = { strokesInput = it },
                    label = { Text(stringResource(R.string.swolf_strokes_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("input_swolf_strokes"),
                )
                OutlinedTextField(
                    value = secondsInput,
                    onValueChange = { secondsInput = it },
                    label = { Text(stringResource(R.string.swolf_seconds_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("input_swolf_seconds"),
                )
            }
            Button(
                onClick = {
                    val res = onCalculateSwolf(selectedStroke, course, strokesInput, secondsInput)
                    if (res != null) {
                        val vel = "%.2f".format(res.velocityMetersPerSecond)
                        lastSwolfPreview = "SWOLF ${res.score} · ${res.rating.label} ($vel m/s)"
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_calculate_swolf"),
            ) {
                Text(stringResource(R.string.btn_log_swolf))
            }
            lastSwolfPreview?.let { preview ->
                Text(
                    text = preview,
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("txt_swolf_result"),
                )
            }
        }
    }
}

@Composable
private fun ProStrokeMatrixCard(state: LaneDeckUiState, onOpenPro: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_pro_matrix"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.pro_matrix_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            if (!state.billing.isPro) {
                Text(
                    text = stringResource(R.string.pro_matrix_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onOpenPro, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.btn_unlock_matrix))
                }
            } else {
                SwimStroke.entries.forEach { stroke ->
                    val css = state.cssTests.firstOrNull { it.strokeEnum == stroke }
                    val swolf = state.swolfLogs.firstOrNull { it.strokeEnum == stroke }
                    val cssText = css?.let { SwimPhysicsEngine.formatTimeMMSS(it.paceSecondsPer100) } ?: "--:--"
                    val swolfText = swolf?.swolfScore?.toString() ?: "--"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stroke.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Text(text = "CSS $cssText · SWOLF $swolfText", style = TabularMetricStyle)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTelemetryCard(
    state: LaneDeckUiState,
    onDeleteCss: (String) -> Unit,
    onDeleteSwolf: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.recent_telemetry_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            state.cssTests.take(5).forEach { css ->
                val formatted = SwimPhysicsEngine.formatTimeMMSS(css.paceSecondsPer100)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "CSS ${css.strokeEnum.code} · $formatted/100${css.courseEnum.unitLabel}",
                        style = TabularMetricStyle,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onDeleteCss(css.id) }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.cd_delete_css),
                        )
                    }
                }
            }
            state.swolfLogs.take(5).forEach { log ->
                val line = "SWOLF ${log.swolfScore} (${log.strokesPerLength} str / ${log.secondsPerLength}s)"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = line, style = TabularMetricStyle, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteSwolf(log.id) }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.cd_delete_swolf),
                        )
                    }
                }
            }
        }
    }
}
