package com.shifthealth.app.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shifthealth.app.R
import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.domain.DisciplineQuote
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.domain.QuoteSource
import com.shifthealth.app.domain.QuoteTopic
import com.shifthealth.app.model.IronWillImportResult
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.ui.theme.QuoteSerifTextStyle
import com.shifthealth.app.ui.theme.QuoteSourceSerifStyle
import com.shifthealth.app.util.AppLanguage
import com.shifthealth.app.util.TimeFormatters
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun QuoteLanguagePillBar(
    selectedMode: QuoteLanguageMode,
    onSelectMode: (QuoteLanguageMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuoteLanguageMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            Surface(
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.clickable { onSelectMode(mode) }
            ) {
                Text(
                    text = mode.pillLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun QuoteDisplayBody(
    quote: DisciplineQuote,
    appLanguage: AppLanguage,
    quoteLanguageMode: QuoteLanguageMode,
    defaultShowTranslation: Boolean,
    textAlign: TextAlign = TextAlign.Start,
    modifier: Modifier = Modifier
) {
    val effectiveLang = DisciplineQuoteRepository.resolveEffectiveLanguage(quoteLanguageMode, appLanguage)
    val hasCompanionTranslation = effectiveLang != appLanguage
    var expandedTranslation by remember(quote.id, defaultShowTranslation, effectiveLang) {
        mutableStateOf(defaultShowTranslation)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "“${quote.text(effectiveLang)}”",
            style = if (effectiveLang == AppLanguage.ZH) {
                QuoteSerifTextStyle.copy(fontWeight = FontWeight.SemiBold)
            } else {
                QuoteSerifTextStyle
            },
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth()
        )

        if (hasCompanionTranslation) {
            if (expandedTranslation) {
                Text(
                    text = quote.text(appLanguage),
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = textAlign,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (expandedTranslation) R.string.quote_hide_translation
                        else R.string.quote_show_translation
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.clickable { expandedTranslation = !expandedTranslation }
                )
                Text(
                    text = "— ${quote.source(effectiveLang)}",
                    style = QuoteSourceSerifStyle,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Text(
                text = "— ${quote.source(effectiveLang)}",
                style = QuoteSourceSerifStyle,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CalmModeDialog(
    appLanguage: AppLanguage,
    quoteLanguageMode: QuoteLanguageMode,
    showQuoteTranslation: Boolean,
    onDismiss: () -> Unit
) {
    var sessionKey by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember(sessionKey) { mutableIntStateOf(0) }
    val totalSeconds = 60
    var quote by remember { mutableStateOf(DisciplineQuoteRepository.randomQuote()) }

    LaunchedEffect(sessionKey) {
        elapsedSeconds = 0
        while (elapsedSeconds < totalSeconds) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val remaining = (totalSeconds - elapsedSeconds).coerceAtLeast(0)
    val completed = remaining == 0

    // 4-7-8 breathing cycle = 19 seconds
    val cycleSec = elapsedSeconds % 19
    val phaseText = when {
        completed -> stringResource(R.string.calm_completed)
        cycleSec < 4 -> stringResource(R.string.calm_phase_inhale)
        cycleSec < 11 -> stringResource(R.string.calm_phase_hold)
        else -> stringResource(R.string.calm_phase_exhale)
    }
    val targetScale = when {
        completed -> 0.78f
        cycleSec < 4 -> 0.98f
        cycleSec < 11 -> 0.98f
        else -> 0.52f
    }
    val animDuration = when {
        cycleSec < 4 -> 3800
        cycleSec < 11 -> 600
        else -> 7600
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = animDuration, easing = FastOutSlowInEasing),
        label = "breath_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.calm_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.calm_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmLotusBreathingCanvas(
                            animatedScale = animatedScale,
                            completed = completed,
                            modifier = Modifier.fillMaxSize()
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (completed) "✓" else "${remaining}s",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            if (!completed) {
                                Text(
                                    text = stringResource(R.string.calm_remaining_seconds, remaining),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = phaseText,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (completed) LocalGardenColors.current.success else MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = LocalGardenColors.current.softPinkSurface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuoteDisplayBody(
                            quote = quote,
                            appLanguage = appLanguage,
                            quoteLanguageMode = quoteLanguageMode,
                            defaultShowTranslation = showQuoteTranslation,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            quote = DisciplineQuoteRepository.randomQuote(quote.id)
                            sessionKey++
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.calm_restart))
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteLibraryDialog(
    appLanguage: AppLanguage,
    quoteLanguageMode: QuoteLanguageMode,
    showQuoteTranslation: Boolean,
    favoriteQuoteIds: Set<String>,
    onSelectQuoteLanguage: (QuoteLanguageMode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTopic by remember { mutableStateOf<QuoteTopic?>(null) }
    var selectedSource by remember { mutableStateOf<QuoteSource?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredQuotes = remember(selectedTopic, selectedSource, favoritesOnly, favoriteQuoteIds, searchQuery) {
        DisciplineQuoteRepository.filterQuotes(
            source = selectedSource,
            topic = selectedTopic,
            favoritesOnly = favoritesOnly,
            favoriteIds = favoriteQuoteIds,
            query = searchQuery
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.discipline_quote_library),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.quote_library_count, filteredQuotes.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                }

                // Quick Quote Language switcher pills
                QuoteLanguagePillBar(
                    selectedMode = quoteLanguageMode,
                    onSelectMode = onSelectQuoteLanguage
                )

                // Keyword search box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.quote_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick 3-Topic Filter Bar (above 14-source bar)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 1.dp)
                ) {
                    items(QuoteTopic.entries) { topic ->
                        val isSelected = selectedTopic == topic
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedTopic = if (isSelected) null else topic
                            },
                            label = {
                                Text(
                                    text = stringResource(topic.labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        )
                    }
                }

                // Horizontal scrollable 14-source & favorites filter bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 1.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSource == null && selectedTopic == null && !favoritesOnly,
                            onClick = {
                                selectedSource = null
                                selectedTopic = null
                                favoritesOnly = false
                            },
                            label = { Text(stringResource(R.string.action_all)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = {
                                favoritesOnly = !favoritesOnly
                                if (favoritesOnly) selectedSource = null
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(stringResource(R.string.quote_filter_favorites, favoriteQuoteIds.size))
                            }
                        )
                    }
                    items(QuoteSource.entries) { source ->
                        FilterChip(
                            selected = selectedSource == source && !favoritesOnly,
                            onClick = {
                                favoritesOnly = false
                                selectedSource = if (selectedSource == source) null else source
                            },
                            label = { Text(stringResource(source.labelRes)) }
                        )
                    }
                }

                if (filteredQuotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.quote_no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredQuotes, key = { it.id }) { item ->
                            QuoteLibraryCardItem(
                                quote = item,
                                appLanguage = appLanguage,
                                quoteLanguageMode = quoteLanguageMode,
                                showQuoteTranslation = showQuoteTranslation,
                                isFavorite = item.id in favoriteQuoteIds,
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteLibraryCardItem(
    quote: DisciplineQuote,
    appLanguage: AppLanguage,
    quoteLanguageMode: QuoteLanguageMode,
    showQuoteTranslation: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isFavorite) MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outline
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            QuoteDisplayBody(
                quote = quote,
                appLanguage = appLanguage,
                quoteLanguageMode = quoteLanguageMode,
                defaultShowTranslation = showQuoteTranslation,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.quote_favorite_remove else R.string.quote_favorite_add
                    ),
                    tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun BulkImportDialog(
    onDismiss: () -> Unit,
    onImport: (rawText: String, onResult: (IronWillImportResult) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var rawText by remember { mutableStateOf("") }
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val loaded = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                }
            }.getOrNull()
            if (loaded != null) {
                rawText = loaded
                resultMessage = null
            } else {
                resultMessage = context.getString(R.string.bulk_import_file_error)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.bulk_import_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = LocalGardenColors.current.softGreenSurface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bulk_import_instructions),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = { filePicker.launch(arrayOf("text/plain", "*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.bulk_import_pick_file))
                    }
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text(stringResource(R.string.bulk_import_paste_hint)) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    minLines = 8
                )

                resultMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.action_close))
                    }
                    Button(
                        enabled = rawText.isNotBlank() && !isImporting,
                        onClick = {
                            isImporting = true
                            onImport(rawText) { res ->
                                isImporting = false
                                val summary = buildString {
                                    append(
                                        context.getString(
                                            R.string.bulk_import_result,
                                            res.importedCount,
                                            res.skippedDuplicates,
                                            res.invalidLines
                                        )
                                    )
                                    res.updatedActiveStartMillis?.let { activeMillis ->
                                        append("\n")
                                        append(
                                            context.getString(
                                                R.string.bulk_import_active_updated,
                                                TimeFormatters.formatDateTimeDisplay(activeMillis)
                                            )
                                        )
                                    }
                                }
                                resultMessage = summary
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.bulk_import_action))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStartTimeDialog(
    initialMillis: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val initialZdt = remember(initialMillis) {
        Instant.ofEpochMilli(initialMillis).atZone(zone)
    }

    var date by remember { mutableStateOf(initialZdt.toLocalDate()) }
    var hour by remember { mutableIntStateOf(initialZdt.hour) }
    var minute by remember { mutableIntStateOf(initialZdt.minute) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val selectedMillis = date.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()
    val isFuture = selectedMillis > System.currentTimeMillis() + 60_000L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.discipline_edit_start_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(TimeFormatters.formatDateFull(date))
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(TimeFormatters.formatClock(hour, minute))
                    }
                }
                if (isFuture) {
                    Text(
                        text = stringResource(R.string.discipline_edit_start_future_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !isFuture, onClick = { onSave(selectedMillis) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_select)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showTimePicker) {
        SimpleTimePickerDialog(
            title = stringResource(R.string.discipline_edit_start_dialog_title),
            initialHour = hour,
            initialMinute = minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                hour = h
                minute = m
                showTimePicker = false
            }
        )
    }
}

@Composable
fun ResetStreakStep1Dialog(
    elapsedText: String,
    onDismiss: () -> Unit,
    onOpenCalmMode: () -> Unit,
    onProceedStep2: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reset_step1_title)) },
        text = {
            Text(stringResource(R.string.reset_step1_body, elapsedText))
        },
        confirmButton = {
            TextButton(onClick = onProceedStep2) {
                Text(stringResource(R.string.reset_step1_continue), color = MaterialTheme.colorScheme.tertiary)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_cancel))
                }
                TextButton(onClick = onOpenCalmMode) {
                    Text(stringResource(R.string.reset_step1_back_calm), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResetStreakStep2Dialog(
    currentStartMillis: Long,
    onDismiss: () -> Unit,
    onConfirmReset: (resetTimeMillis: Long, note: String) -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val nowZdt = remember { Instant.now().atZone(zone) }

    var resetDate by remember { mutableStateOf(nowZdt.toLocalDate()) }
    var resetHour by remember { mutableIntStateOf(nowZdt.hour) }
    var resetMinute by remember { mutableIntStateOf(nowZdt.minute) }
    var note by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val triggerOptions = listOf(
        stringResource(R.string.trigger_night_shift),
        stringResource(R.string.trigger_stress),
        stringResource(R.string.trigger_scrolling),
        stringResource(R.string.trigger_fatigue),
        stringResource(R.string.trigger_boredom)
    )

    val resetMillis = resetDate.atTime(LocalTime.of(resetHour, resetMinute))
        .atZone(zone).toInstant().toEpochMilli()
    val isValid = resetMillis >= currentStartMillis

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reset_step2_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.reset_step2_time_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(TimeFormatters.formatDateFull(resetDate))
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(TimeFormatters.formatClock(resetHour, resetMinute))
                    }
                }

                if (!isValid) {
                    Text(
                        text = stringResource(R.string.reset_invalid_time),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Text(
                    text = stringResource(R.string.reset_step2_triggers_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    triggerOptions.forEach { trigger ->
                        val selected = note.contains(trigger, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                note = if (selected) {
                                    note.replace(trigger, "").replace(", ,", ",").trim(' ', ',')
                                } else {
                                    if (note.isBlank()) trigger else "$note, $trigger"
                                }
                            },
                            label = { Text(trigger, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.reset_step2_note_label)) },
                    placeholder = { Text(stringResource(R.string.reset_step2_note_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = { onConfirmReset(resetMillis, note) }
            ) {
                Text(stringResource(R.string.reset_step2_confirm), color = MaterialTheme.colorScheme.tertiary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = resetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        resetDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_select)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showTimePicker) {
        SimpleTimePickerDialog(
            title = stringResource(R.string.reset_step2_time_label),
            initialHour = resetHour,
            initialMinute = resetMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                resetHour = h
                resetMinute = m
                showTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplineStreakEditorDialog(
    initialStreak: DisciplineStreakEntity?,
    onDismiss: () -> Unit,
    onSave: (startMillis: Long, endMillis: Long, note: String) -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val initEnd = remember(initialStreak) {
        if (initialStreak != null) Instant.ofEpochMilli(initialStreak.endTimeMillis).atZone(zone)
        else Instant.now().atZone(zone)
    }
    val initStart = remember(initialStreak) {
        if (initialStreak != null) Instant.ofEpochMilli(initialStreak.startTimeMillis).atZone(zone)
        else initEnd.minusDays(3)
    }

    var startDate by remember { mutableStateOf(initStart.toLocalDate()) }
    var startHour by remember { mutableIntStateOf(initStart.hour) }
    var startMinute by remember { mutableIntStateOf(initStart.minute) }

    var endDate by remember { mutableStateOf(initEnd.toLocalDate()) }
    var endHour by remember { mutableIntStateOf(initEnd.hour) }
    var endMinute by remember { mutableIntStateOf(initEnd.minute) }
    var note by remember { mutableStateOf(initialStreak?.note ?: "") }

    var showStartDate by remember { mutableStateOf(false) }
    var showStartTime by remember { mutableStateOf(false) }
    var showEndDate by remember { mutableStateOf(false) }
    var showEndTime by remember { mutableStateOf(false) }

    val startMillis = startDate.atTime(LocalTime.of(startHour, startMinute)).atZone(zone).toInstant().toEpochMilli()
    val endMillis = endDate.atTime(LocalTime.of(endHour, endMinute)).atZone(zone).toInstant().toEpochMilli()
    val isValid = endMillis > startMillis

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (initialStreak == null) R.string.discipline_streak_add_title
                    else R.string.discipline_streak_edit_title
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.discipline_streak_start_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { showStartDate = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Text(TimeFormatters.formatDateFull(startDate))
                    }
                    OutlinedButton(onClick = { showStartTime = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(0.8f)) {
                        Text(TimeFormatters.formatClock(startHour, startMinute))
                    }
                }

                Text(
                    text = stringResource(R.string.discipline_streak_end_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = { showEndDate = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Text(TimeFormatters.formatDateFull(endDate))
                    }
                    OutlinedButton(onClick = { showEndTime = true }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(0.8f)) {
                        Text(TimeFormatters.formatClock(endHour, endMinute))
                    }
                }

                if (!isValid) {
                    Text(
                        text = stringResource(R.string.discipline_streak_invalid_range),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.sleep_editor_note_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(enabled = isValid, onClick = { onSave(startMillis, endMillis, note) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showStartDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        startDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showStartDate = false
                }) { Text(stringResource(R.string.action_select)) }
            },
            dismissButton = {
                TextButton(onClick = { showStartDate = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) { DatePicker(state = state) }
    }

    if (showEndDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = endDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        endDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showEndDate = false
                }) { Text(stringResource(R.string.action_select)) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDate = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) { DatePicker(state = state) }
    }

    if (showStartTime) {
        SimpleTimePickerDialog(
            title = stringResource(R.string.discipline_streak_start_label),
            initialHour = startHour,
            initialMinute = startMinute,
            onDismiss = { showStartTime = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                showStartTime = false
            }
        )
    }

    if (showEndTime) {
        SimpleTimePickerDialog(
            title = stringResource(R.string.discipline_streak_end_label),
            initialHour = endHour,
            initialMinute = endMinute,
            onDismiss = { showEndTime = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                showEndTime = false
            }
        )
    }
}
