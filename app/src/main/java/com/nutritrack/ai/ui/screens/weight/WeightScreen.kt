package com.nutritrack.ai.ui.screens.weight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.data.local.WeightLogEntity
import com.nutritrack.ai.domain.InputValidation
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.components.nutriFieldColors
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import com.nutritrack.ai.ui.util.formatFullDate
import com.nutritrack.ai.ui.util.formatMediumDate
import com.nutritrack.ai.ui.util.formatShortDate
import com.nutritrack.ai.ui.util.formatSignedWeight
import com.nutritrack.ai.ui.util.formatWeight
import com.nutritrack.ai.ui.util.relativeDayLabel
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun WeightScreen(
    viewModel: WeightViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var input by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var initialized by rememberSaveable { mutableStateOf(false) }

    val todayEntry = state.todayEntry

    // Fill the field once with today's stored weight (if any) after the list has loaded.
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading && !initialized) {
            input = todayEntry?.let { formatWeight(it.weightKg) }.orEmpty()
            initialized = true
        }
    }

    // Keep the field in sync when today's entry is first created or removed from history.
    LaunchedEffect(todayEntry?.id) {
        if (initialized) {
            input = todayEntry?.let { formatWeight(it.weightKg) }.orEmpty()
            submitted = false
        }
    }

    val parsedWeight = InputValidation.parseWeightKg(input)
    val inputError = if (submitted && parsedWeight == null) {
        "Enter a weight between 20 and 500 kg"
    } else {
        null
    }

    fun saveWeight() {
        submitted = true
        val weight = parsedWeight ?: return
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.saveTodayWeight(weight)
        submitted = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(nutriScreenBackgroundBrush()),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).statusBarsPadding(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "header") {
                    Column {
                        Text(text = "Weight", style = MaterialTheme.typography.headlineMedium, color = scheme.onSurface)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Track the trend, not the daily noise.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }

                item(key = "latest") {
                    val latest = state.latestEntry
                    when {
                        state.isLoading -> {
                            AppCard(modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = scheme.secondary, modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                                }
                            }
                        }

                        latest == null -> {
                            AppCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(extended.accentContainer, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MonitorWeight,
                                            contentDescription = null,
                                            tint = extended.accentText,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "No weigh-ins yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = scheme.onSurface,
                                        )
                                        Text(
                                            text = "Log today's weight below to start your trend.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            LatestWeightCard(
                                state = state,
                                latest = latest,
                                previous = state.previousEntry,
                            )
                        }
                    }
                }

                item(key = "log") {
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (todayEntry != null) "Update today's weight" else "Today's weigh-in",
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatFullDate(LocalDate.now()),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = input,
                            onValueChange = { raw ->
                                input = InputValidation.sanitizeDecimal(raw, maxDecimals = 2)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Weight") },
                            suffix = { Text("kg") },
                            placeholder = { Text("e.g. 72.4") },
                            singleLine = true,
                            isError = inputError != null,
                            supportingText = {
                                Text(text = inputError ?: "Stored on this device only.")
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = nutriFieldColors(),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = scheme.onSurface,
                                fontFeatureSettings = "tnum",
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { saveWeight() }),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { saveWeight() },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary,
                            ),
                        ) {
                            Text(
                                text = if (todayEntry != null) "Update weight" else "Save weight",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }

                item(key = "history") {
                    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "History",
                                style = MaterialTheme.typography.titleLarge,
                                color = scheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = when (state.entries.size) {
                                    0 -> "Empty"
                                    1 -> "1 entry"
                                    else -> "${state.entries.size} entries"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                        if (state.entries.isEmpty()) {
                            Text(
                                text = "Your saved weigh-ins will appear here. You can remove a mistaken entry at any time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 16.dp),
                            )
                        } else {
                            val today = state.todayEpochDay
                            state.entries.forEachIndexed { index, entry ->
                                if (index > 0) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = extended.border)
                                }
                                val older = state.entries.getOrNull(index + 1)
                                WeightHistoryRow(
                                    entry = entry,
                                    todayEpochDay = today,
                                    previousWeightKg = older?.weightKg,
                                    onDelete = { viewModel.deleteEntry(entry) },
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                item(key = "note") {
                    Text(
                        text = "Weight naturally fluctuates by a kilogram or more from day to day. Compare weekly averages for a clearer picture.",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun LatestWeightCard(
    state: WeightUiState,
    latest: WeightLogEntity,
    previous: WeightLogEntity?,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    AppCard(modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compact = maxWidth < 260.dp
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Latest weigh-in", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatWeight(latest.weightKg),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = scheme.onSurface,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "kg",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = relativeDayLabel(LocalDate.ofEpochDay(latest.dateEpochDay), LocalDate.ofEpochDay(state.todayEpochDay)) +
                            " · ${formatShortDate(LocalDate.ofEpochDay(latest.dateEpochDay))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (previous == null) {
                        Text(
                            text = "Log another day to see your trend.",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    } else {
                        val delta = latest.weightKg - previous.weightKg
                        val positive = delta > 0.05
                        val negative = delta < -0.05
                        val color = when {
                            negative -> extended.positive
                            positive -> extended.warning
                            else -> scheme.onSurfaceVariant
                        }
                        val description = when {
                            negative -> "${formatSignedWeight(delta)} kg since last weigh-in"
                            positive -> "${formatSignedWeight(delta)} kg since last weigh-in"
                            else -> "No change since last weigh-in"
                        }
                        Text(
                            text = description,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = color,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                WeightTrendChart(
                    entries = state.chartEntries,
                    modifier = Modifier.width(if (compact) 84.dp else 116.dp).height(if (compact) 64.dp else 76.dp),
                )
            }
        }
    }
}

@Composable
private fun WeightTrendChart(entries: List<WeightLogEntity>, modifier: Modifier = Modifier) {
    val extended = NutriTheme.colors
    val scheme = MaterialTheme.colorScheme
    val borderColor = extended.border
    val lineColor = extended.lunch
    val dotColor = extended.accent
    val dotCenterColor = scheme.surface
    Canvas(modifier = modifier) {
        if (entries.isEmpty()) return@Canvas
        val baseline = size.height - 1.dp.toPx()
        drawLine(
            color = borderColor,
            start = Offset(0f, baseline),
            end = Offset(size.width, baseline),
            strokeWidth = 1.dp.toPx(),
        )
        val weights = entries.map { it.weightKg }
        if (weights.size == 1) {
            drawCircle(
                color = dotColor,
                radius = 4.5.dp.toPx(),
                center = Offset(size.width / 2f, baseline - size.height * 0.45f),
            )
            return@Canvas
        }
        val minWeight = weights.min()
        val maxWeight = weights.max()
        val range = (maxWeight - minWeight).takeIf { it > 0.05 } ?: 1.0
        val topPadding = size.height * 0.16f
        val chartHeight = baseline - topPadding
        val horizontalPadding = 5.dp.toPx()
        val usableWidth = size.width - horizontalPadding * 2f
        val points = weights.mapIndexed { index, weight ->
            val x = horizontalPadding + usableWidth * index / (weights.size - 1)
            val y = topPadding + (1f - ((weight - minWeight) / range).toFloat()) * chartHeight
            Offset(x, y)
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(points.last().x, baseline)
            lineTo(points.first().x, baseline)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.26f), Color.Transparent)),
        )
        drawPath(
            path = line,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        points.dropLast(1).forEach { point ->
            drawCircle(color = lineColor, radius = 2.2.dp.toPx(), center = point)
        }
        drawCircle(color = dotColor, radius = 4.5.dp.toPx(), center = points.last())
        drawCircle(color = dotCenterColor, radius = 1.8.dp.toPx(), center = points.last())
    }
}

@Composable
private fun WeightHistoryRow(
    entry: WeightLogEntity,
    todayEpochDay: Long,
    previousWeightKg: Double?,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val date = LocalDate.ofEpochDay(entry.dateEpochDay)
    val today = LocalDate.ofEpochDay(todayEpochDay)
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = relativeDayLabel(date, today),
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
            )
            Text(
                text = formatMediumDate(date),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
        if (previousWeightKg != null) {
            val delta = entry.weightKg - previousWeightKg
            val color = when {
                delta < -0.05 -> extended.positive
                delta > 0.05 -> extended.warning
                else -> scheme.onSurfaceVariant
            }
            Text(
                text = if (abs(delta) <= 0.05) "—" else "${formatSignedWeight(delta)} kg",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = color,
                modifier = Modifier.padding(end = 14.dp),
            )
        }
        Text(
            text = "${formatWeight(entry.weightKg)} kg",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = scheme.onSurface,
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Remove weigh-in from ${formatMediumDate(date)}",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
