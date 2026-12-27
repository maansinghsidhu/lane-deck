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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.domain.CssResult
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
    onCalculateCss: (SwimStroke, PoolCourse, Double, String, Double, String) -> CssResult?,
    onCalculateSwolf: (SwimStroke, PoolCourse, String, String) -> SwolfResult?,
    onDeleteCss: (String) -> Unit,
    onDeleteSwolf: (String) -> Unit,
    onOpenPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedStrokeName by rememberSaveable { mutableStateOf(SwimStroke.FREESTYLE.name) }
    var t400Input by rememberSaveable { mutableStateOf("6:08") }
    var t200Input by rememberSaveable { mutableStateOf("2:54") }
    var strokesInput by rememberSaveable { mutableStateOf("16") }
    var secondsInput by rememberSaveable { mutableStateOf("21") }
    var lastCssPreview by rememberSaveable { mutableStateOf<String?>(null) }
    var lastSwolfPreview by rememberSaveable { mutableStateOf<String?>(null) }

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
            text = "CSS & SWOLF Lab",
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
                        if (locked) {
                            onOpenPro()
                        } else {
                            selectedStrokeName = stroke.name
                        }
                    },
                    label = { Text(stroke.label) },
                    trailingIcon = if (locked) {
                        { Icon(Icons.Default.Lock, contentDescription = "Pro feature") }
                    } else {
                        null
                    },
                )
            }
        }

        // CSS Calculator Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Critical Swim Speed (400${course.unitLabel} / 200${course.unitLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = t400Input,
                        onValueChange = { t400Input = it },
                        label = { Text("400${course.unitLabel} Time (m:ss)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_t400"),
                    )
                    OutlinedTextField(
                        value = t200Input,
                        onValueChange = { t200Input = it },
                        label = { Text("200${course.unitLabel} Time (m:ss)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_t200"),
                    )
                }

                Button(
                    onClick = {
                        val longM = course.lengthMeters * (400.0 / 25.0)
                        val shortM = course.lengthMeters * (200.0 / 25.0)
                        val dLong = if (course == PoolCourse.SC_25Y) longM else 400.0
                        val dShort = if (course == PoolCourse.SC_25Y) shortM else 200.0
                        val res = onCalculateCss(
                            selectedStroke,
                            course,
                            dLong,
                            t400Input,
                            dShort,
                            t200Input,
                        )
                        if (res != null) {
                            lastCssPreview = "${res.formattedPace100} / 100${course.unitLabel} " +
                                "(${"%.2f".format(res.cssMetersPerSecond)} m/s)"
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_calculate_css"),
                ) {
                    Text("Compute & Save CSS Pace")
                }

                val shownCss = lastCssPreview
                    ?: "${SwimPhysicsEngine.formatTimeMMSS(state.latestCssPace100)} / 100${course.unitLabel}"
                Text(
                    text = "Current CSS: $shownCss",
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_css_result"),
                )

                HorizontalDivider()
                TrainingZone.entries.forEach { zone ->
                    val pace = (state.latestCssPace100 + zone.offsetSecondsPer100).coerceAtLeast(20)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(zone.label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${SwimPhysicsEngine.formatTimeMMSS(pace)} / 100${course.unitLabel}",
                            style = TabularMetricStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // SWOLF Calculator Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "SWOLF Stroke Efficiency (${course.shortLabel} length)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = strokesInput,
                        onValueChange = { strokesInput = it },
                        label = { Text("Strokes / length") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_swolf_strokes"),
                    )
                    OutlinedTextField(
                        value = secondsInput,
                        onValueChange = { secondsInput = it },
                        label = { Text("Seconds / length") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_swolf_seconds"),
                    )
                }
                Button(
                    onClick = {
                        val res = onCalculateSwolf(selectedStroke, course, strokesInput, secondsInput)
                        if (res != null) {
                            lastSwolfPreview = "SWOLF ${res.score} · ${res.rating.label} " +
                                "(${"%.2f".format(res.velocityMetersPerSecond)} m/s)"
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_calculate_swolf"),
                ) {
                    Text("Log SWOLF Score")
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

        // Pro Multi-Stroke Matrix
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Multi-Stroke CSS & SWOLF Matrix",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (!state.billing.isPro) {
                    Text(
                        text = "Track Backstroke, Breaststroke, Butterfly & IM longitudinal analytics with LaneDeck Pro.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onOpenPro, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Unlock Multi-Stroke Matrix")
                    }
                } else {
                    SwimStroke.entries.forEach { stroke ->
                        val css = state.cssTests.firstOrNull { it.strokeEnum == stroke }
                        val swolf = state.swolfLogs.firstOrNull { it.strokeEnum == stroke }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(stroke.label, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "CSS ${css?.let { SwimPhysicsEngine.formatTimeMMSS(it.paceSecondsPer100) } ?: "--:--"} · " +
                                    "SWOLF ${swolf?.swolfScore ?: "--"}",
                                style = TabularMetricStyle,
                            )
                        }
                    }
                }
            }
        }

        if (state.cssTests.isNotEmpty() || state.swolfLogs.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Recent Telemetry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    state.cssTests.take(5).forEach { css ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "CSS ${css.strokeEnum.code} · " +
                                    "${SwimPhysicsEngine.formatTimeMMSS(css.paceSecondsPer100)}/100${css.courseEnum.unitLabel}",
                                style = TabularMetricStyle,
                            )
                            IconButton(onClick = { onDeleteCss(css.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete CSS record")
                            }
                        }
                    }
                    state.swolfLogs.take(5).forEach { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "SWOLF ${log.swolfScore} (${log.strokesPerLength} str / ${log.secondsPerLength}s)",
                                style = TabularMetricStyle,
                            )
                            IconButton(onClick = { onDeleteSwolf(log.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete SWOLF record")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
