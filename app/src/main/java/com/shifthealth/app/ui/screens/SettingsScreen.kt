package com.shifthealth.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shifthealth.app.R
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.domain.GistSyncResult
import com.shifthealth.app.model.BackupRestoreSummary
import com.shifthealth.app.model.BedtimeAntiDisturbMode
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.model.WidgetBackgroundStyle
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.CultivationJadeSealIcon
import com.shifthealth.app.ui.components.FireFlameIcon
import com.shifthealth.app.ui.components.NatureLeafIcon
import com.shifthealth.app.ui.components.RtocInkBrushIcon
import com.shifthealth.app.ui.components.SimpleTimePickerDialog
import com.shifthealth.app.ui.components.WarriorShieldSwordIcon
import com.shifthealth.app.ui.theme.CultivationDarkBackground
import com.shifthealth.app.ui.theme.CultivationDarkPrimary
import com.shifthealth.app.ui.theme.CultivationDarkSecondary
import com.shifthealth.app.ui.theme.CultivationLightBackground
import com.shifthealth.app.ui.theme.CultivationLightPrimary
import com.shifthealth.app.ui.theme.DarkBackground
import com.shifthealth.app.ui.theme.DarkPrimary
import com.shifthealth.app.ui.theme.FireDarkBackground
import com.shifthealth.app.ui.theme.FireDarkPrimary
import com.shifthealth.app.ui.theme.FireDarkSecondary
import com.shifthealth.app.ui.theme.FireLightBackground
import com.shifthealth.app.ui.theme.FireLightPrimary
import com.shifthealth.app.ui.theme.FireLightSecondary
import com.shifthealth.app.ui.theme.LightBackground
import com.shifthealth.app.ui.theme.LightPrimary
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.ui.theme.RtocDarkBackground
import com.shifthealth.app.ui.theme.RtocDarkPrimary
import com.shifthealth.app.ui.theme.RtocLightBackground
import com.shifthealth.app.ui.theme.RtocLightPrimary
import com.shifthealth.app.ui.theme.RtocLightSecondary
import com.shifthealth.app.ui.theme.WarriorDarkBackground
import com.shifthealth.app.ui.theme.WarriorDarkPrimary
import com.shifthealth.app.ui.theme.WarriorDarkSecondary
import com.shifthealth.app.ui.theme.WarriorLightBackground
import com.shifthealth.app.ui.theme.WarriorLightPrimary
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.AppLanguage
import com.shifthealth.app.util.LocaleHelper
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.util.PermissionHelper
import com.shifthealth.app.util.TimeFormatters
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: ShiftHealthUiState,
    onUpdateThemeStyle: (ThemeStyle) -> Unit,
    onUpdateNatureThemeMode: (ThemeMode) -> Unit,
    onUpdateWarriorThemeMode: (ThemeMode) -> Unit,
    onUpdateRtocThemeMode: (ThemeMode) -> Unit,
    onUpdateCultivationThemeMode: (ThemeMode) -> Unit,
    onUpdateFireThemeMode: (ThemeMode) -> Unit,
    onUpdateAutoDarkOnK3OrSleep: (Boolean) -> Unit,
    onUpdateQuoteLanguage: (QuoteLanguageMode) -> Unit,
    onUpdateShowQuoteTranslation: (Boolean) -> Unit,
    onUpdateWorkoutWeeklyGoal: (Int) -> Unit,
    onUpdateSleepThreshold: (Int) -> Unit,
    onUpdateAutoRotation: (enabled: Boolean, anchorDate: LocalDate, anchorShift: ShiftType) -> Unit,
    onUpdateBedtime: (ShiftType, BedtimeConfig) -> Unit,
    onUpdateBufferK3Bedtime: (BedtimeConfig) -> Unit,
    onUpdateTightK2ToK1Bedtime: (BedtimeConfig) -> Unit,
    onUpdateGoodSleepNotification: (Boolean) -> Unit,
    onUpdateBedtimeAntiDisturbMode: (BedtimeAntiDisturbMode) -> Unit,
    onUpdateBedtimeIdleThreshold: (Int) -> Unit,
    onUpdateBedtimeRespectDnd: (Boolean) -> Unit,
    onUpdateWidgetStyle: (WidgetBackgroundStyle) -> Unit,
    onUpdateWidgetOpacity: (Int) -> Unit,
    onUpdateWidgetShowGardenDays: (Boolean) -> Unit,
    onUpdateGardenAnimations: (Boolean) -> Unit,
    onPermissionsChanged: () -> Unit,
    onExportBackup: ((Result<String>) -> Unit) -> Unit,
    onImportBackup: (String, (Result<BackupRestoreSummary>) -> Unit) -> Unit,
    onUpdateGistSyncConfig: (token: String, gistId: String) -> Unit,
    onUpdateGistAutoSync: (Boolean) -> Unit,
    onSyncGistNow: ((Result<GistSyncResult>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    val settings = uiState.settings
    val permissions = uiState.permissions
    val currentLanguage = LocaleHelper.getCurrentLanguage(context)

    var widgetOpacitySlider by remember(settings.widgetSettings.opacityPercent) {
        mutableFloatStateOf(settings.widgetSettings.opacityPercent.toFloat())
    }
    var editingBedtimeShift by remember { mutableStateOf<ShiftType?>(null) }
    var editingTransitionBedtime by remember { mutableStateOf<String?>(null) }
    var backupStatusText by remember { mutableStateOf<String?>(null) }
    var backupStatusIsError by remember { mutableStateOf(false) }
    var gistTokenInput by remember(settings.gistSync.token) { mutableStateOf(settings.gistSync.token) }
    var gistIdInput by remember(settings.gistSync.gistId) { mutableStateOf(settings.gistSync.gistId) }
    var gistSyncing by remember { mutableStateOf(false) }
    var gistStatusText by remember { mutableStateOf<String?>(null) }
    var gistStatusIsError by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsChanged()
        if (!granted) {
            PermissionHelper.openNotificationSettings(context)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackup { result ->
                result.onSuccess { json ->
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Output stream unavailable")
                    }.onSuccess {
                        backupStatusIsError = false
                        backupStatusText = context.getString(R.string.backup_export_success)
                    }.onFailure { err ->
                        backupStatusIsError = true
                        backupStatusText = context.getString(
                            R.string.backup_export_error,
                            err.localizedMessage ?: "IO Error"
                        )
                    }
                }.onFailure { err ->
                    backupStatusIsError = true
                    backupStatusText = context.getString(
                        R.string.backup_export_error,
                        err.localizedMessage ?: "Error"
                    )
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val readResult = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: error("Input stream unavailable")
            }
            readResult.onSuccess { jsonText ->
                onImportBackup(jsonText) { importResult ->
                    importResult.onSuccess { summary ->
                        backupStatusIsError = false
                        backupStatusText = context.getString(
                            R.string.backup_import_success,
                            summary.workoutDaysCount,
                            summary.sleepSessionsCount,
                            summary.disciplineStreaksCount
                        )
                    }.onFailure { err ->
                        backupStatusIsError = true
                        backupStatusText = context.getString(
                            R.string.backup_import_error,
                            err.localizedMessage ?: "JSON Error"
                        )
                    }
                }
            }.onFailure { err ->
                backupStatusIsError = true
                backupStatusText = context.getString(
                    R.string.backup_import_error,
                    err.localizedMessage ?: "IO Error"
                )
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 0A. Theme Style & Per-Theme Light/Dark Mode Selector Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.settings_theme_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_theme_dual_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Card 1: Nature Garden Theme with its own Light / Dark / System brightness bar
                    ThemeStyleOptionCard(
                        title = stringResource(R.string.theme_style_nature_title),
                        subtitle = stringResource(R.string.theme_style_nature_desc),
                        isActiveStyle = settings.themeStyle == ThemeStyle.NATURE,
                        selectedMode = settings.natureThemeMode,
                        lightLabel = stringResource(R.string.theme_nature_light),
                        darkLabel = stringResource(R.string.theme_nature_dark),
                        systemLabel = stringResource(R.string.theme_system),
                        accentColor = LightPrimary,
                        swatchColors = listOf(LightBackground, LightPrimary, DarkPrimary, DarkBackground),
                        iconContent = { tint ->
                            NatureLeafIcon(tint = tint, modifier = Modifier.size(20.dp))
                        },
                        onSelectStyle = { onUpdateThemeStyle(ThemeStyle.NATURE) },
                        onSelectMode = { mode -> onUpdateNatureThemeMode(mode) }
                    )

                    // Card 2: Red Warrior Theme with its own Light / Dark / System brightness bar
                    ThemeStyleOptionCard(
                        title = stringResource(R.string.theme_style_warrior_title),
                        subtitle = stringResource(R.string.theme_style_warrior_desc),
                        isActiveStyle = settings.themeStyle == ThemeStyle.WARRIOR,
                        selectedMode = settings.warriorThemeMode,
                        lightLabel = stringResource(R.string.theme_warrior_light),
                        darkLabel = stringResource(R.string.theme_warrior_dark),
                        systemLabel = stringResource(R.string.theme_system),
                        accentColor = WarriorDarkPrimary,
                        swatchColors = listOf(
                            WarriorLightBackground,
                            WarriorLightPrimary,
                            WarriorDarkSecondary,
                            WarriorDarkBackground
                        ),
                        iconContent = { tint ->
                            WarriorShieldSwordIcon(tint = tint, modifier = Modifier.size(20.dp))
                        },
                        onSelectStyle = { onUpdateThemeStyle(ThemeStyle.WARRIOR) },
                        onSelectMode = { mode -> onUpdateWarriorThemeMode(mode) }
                    )

                    // Card 3: RTOC (Hand-drawn Sumi-e Ink Wash Seo Eun-hyun)
                    ThemeStyleOptionCard(
                        title = stringResource(R.string.theme_style_rtoc_title),
                        subtitle = stringResource(R.string.theme_style_rtoc_desc),
                        isActiveStyle = settings.themeStyle == ThemeStyle.RTOC,
                        selectedMode = settings.rtocThemeMode,
                        lightLabel = stringResource(R.string.theme_rtoc_light),
                        darkLabel = stringResource(R.string.theme_rtoc_dark),
                        systemLabel = stringResource(R.string.theme_system),
                        accentColor = RtocLightPrimary,
                        swatchColors = listOf(
                            RtocLightBackground,
                            RtocLightPrimary,
                            RtocLightSecondary,
                            RtocDarkPrimary,
                            RtocDarkBackground
                        ),
                        iconContent = { tint ->
                            RtocInkBrushIcon(tint = tint, modifier = Modifier.size(20.dp))
                        },
                        onSelectStyle = { onUpdateThemeStyle(ThemeStyle.RTOC) },
                        onSelectMode = { mode -> onUpdateRtocThemeMode(mode) }
                    )

                    // Card 4: RTOC Cultivation (Minimal Sandbox Seo Eun-hyun)
                    ThemeStyleOptionCard(
                        title = stringResource(R.string.theme_style_cultivation_title),
                        subtitle = stringResource(R.string.theme_style_cultivation_desc),
                        isActiveStyle = settings.themeStyle == ThemeStyle.CULTIVATION,
                        selectedMode = settings.cultivationThemeMode,
                        lightLabel = stringResource(R.string.theme_cultivation_light),
                        darkLabel = stringResource(R.string.theme_cultivation_dark),
                        systemLabel = stringResource(R.string.theme_system),
                        accentColor = CultivationLightPrimary,
                        swatchColors = listOf(
                            CultivationLightBackground,
                            CultivationLightPrimary,
                            CultivationDarkPrimary,
                            CultivationDarkSecondary,
                            CultivationDarkBackground
                        ),
                        iconContent = { tint ->
                            CultivationJadeSealIcon(tint = tint, modifier = Modifier.size(20.dp))
                        },
                        onSelectStyle = { onUpdateThemeStyle(ThemeStyle.CULTIVATION) },
                        onSelectMode = { mode -> onUpdateCultivationThemeMode(mode) }
                    )

                    // Card 4: Fire Flame Theme ("Lửa") with its own Light / Dark / System brightness bar
                    ThemeStyleOptionCard(
                        title = stringResource(R.string.theme_style_fire_title),
                        subtitle = stringResource(R.string.theme_style_fire_desc),
                        isActiveStyle = settings.themeStyle == ThemeStyle.FIRE,
                        selectedMode = settings.fireThemeMode,
                        lightLabel = stringResource(R.string.theme_fire_light),
                        darkLabel = stringResource(R.string.theme_fire_dark),
                        systemLabel = stringResource(R.string.theme_system),
                        accentColor = FireLightPrimary,
                        swatchColors = listOf(
                            FireLightBackground,
                            FireLightPrimary,
                            FireLightSecondary,
                            FireDarkPrimary,
                            FireDarkBackground
                        ),
                        iconContent = { tint ->
                            FireFlameIcon(tint = tint, modifier = Modifier.size(20.dp))
                        },
                        onSelectStyle = { onUpdateThemeStyle(ThemeStyle.FIRE) },
                        onSelectMode = { mode -> onUpdateFireThemeMode(mode) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_auto_dark_k3_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_auto_dark_k3_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.autoDarkOnK3OrSleep,
                            onCheckedChange = onUpdateAutoDarkOnK3OrSleep
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_garden_anim_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_garden_anim_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.gardenAnimationsEnabled,
                            onCheckedChange = onUpdateGardenAnimations
                        )
                    }
                }
            }
        }

        // 0B. Language Selector Card (VI / EN / ZH)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.settings_language_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_language_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = currentLanguage == lang
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    LocaleHelper.setAppLanguage(lang)
                                    onPermissionsChanged()
                                },
                                label = { Text(lang.nativeName, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 0C. Independent Quote Language Card
        item {
            val quoteLangOptions = listOf(
                QuoteLanguageMode.FOLLOW_APP to stringResource(R.string.quote_lang_follow_app),
                QuoteLanguageMode.VI to "Tiếng Việt",
                QuoteLanguageMode.EN to "English",
                QuoteLanguageMode.ZH to "中文"
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.settings_quote_lang_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_quote_lang_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quoteLangOptions.forEach { (mode, label) ->
                            FilterChip(
                                selected = settings.quoteLanguage == mode,
                                onClick = { onUpdateQuoteLanguage(mode) },
                                label = { Text(label) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_quote_translation_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_quote_translation_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.showQuoteTranslation,
                            onCheckedChange = onUpdateShowQuoteTranslation
                        )
                    }
                }
            }
        }

        // 0D. Home Screen Quote Widget Settings Card
        item {
            val widgetStyleOptions = listOf(
                WidgetBackgroundStyle.AUTO_THEME to R.string.settings_widget_style_auto_theme,
                WidgetBackgroundStyle.DARK_GLASS to R.string.settings_widget_style_dark_glass,
                WidgetBackgroundStyle.LIGHT_GARDEN to R.string.settings_widget_style_light_garden,
                WidgetBackgroundStyle.WARRIOR_RED to R.string.settings_widget_style_warrior_red,
                WidgetBackgroundStyle.RTOC_INK to R.string.settings_widget_style_rtoc_ink,
                WidgetBackgroundStyle.CULTIVATION_STAR to R.string.settings_widget_style_cultivation_star,
                WidgetBackgroundStyle.FIRE_FLAME to R.string.settings_widget_style_fire_flame,
                WidgetBackgroundStyle.TRANSPARENT to R.string.settings_widget_style_transparent
            )
            val widgetSettings = settings.widgetSettings
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.settings_widget_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_widget_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.settings_widget_style_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        widgetStyleOptions.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { (style, labelRes) ->
                                    val isSelected = widgetSettings.style == style
                                    Surface(
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outline
                                            }
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onUpdateWidgetStyle(style) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val dotColor = when (style) {
                                                WidgetBackgroundStyle.WARRIOR_RED -> WarriorDarkPrimary
                                                WidgetBackgroundStyle.RTOC_INK -> RtocLightPrimary
                                                WidgetBackgroundStyle.CULTIVATION_STAR -> CultivationDarkPrimary
                                                WidgetBackgroundStyle.FIRE_FLAME -> FireDarkPrimary
                                                WidgetBackgroundStyle.AUTO_THEME -> MaterialTheme.colorScheme.primary
                                                else -> null
                                            }
                                            if (dotColor != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = stringResource(labelRes),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (widgetSettings.style != WidgetBackgroundStyle.TRANSPARENT) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(
                                    R.string.settings_widget_opacity_label,
                                    widgetOpacitySlider.roundToInt()
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Slider(
                                value = widgetOpacitySlider,
                                onValueChange = { raw ->
                                    widgetOpacitySlider = ((raw / 5f).roundToInt() * 5f).coerceIn(0f, 80f)
                                },
                                onValueChangeFinished = {
                                    onUpdateWidgetOpacity(widgetOpacitySlider.roundToInt())
                                },
                                valueRange = 0f..80f,
                                steps = 15
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_widget_show_days_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_widget_show_days_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = widgetSettings.showGardenDays,
                            onCheckedChange = onUpdateWidgetShowGardenDays
                        )
                    }
                }
            }
        }

        // 1. Weekly Home Workout Goal Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                stringResource(R.string.settings_workout_goal_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.settings_workout_goal_value,
                                settings.workoutWeeklyGoal
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = stringResource(R.string.settings_workout_goal_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(2, 3, 4, 5, 6, 7).forEach { target ->
                            FilterChip(
                                selected = settings.workoutWeeklyGoal == target,
                                onClick = { onUpdateWorkoutWeeklyGoal(target) },
                                label = { Text("$target") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Sleep Threshold Card
        item {
            val thresholdOptions = listOf(120, 150, 180, 210, 240, 270, 300)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            stringResource(R.string.settings_sleep_threshold_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_sleep_threshold_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        thresholdOptions.forEach { mins ->
                            FilterChip(
                                selected = settings.sleepThresholdMinutes == mins,
                                onClick = { onUpdateSleepThreshold(mins) },
                                label = { Text(TimeFormatters.formatDuration(context, mins)) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    // Compact Sleep Monitor Diagnostics (Service alive + Offline check + Last evaluation)
                    val diag = remember(uiState.sleepHistory.size, uiState.pendingRestSessions.size) {
                        ScreenStateStore.getDiagnosticInfo(context)
                    }
                    val isOfflineNow = remember(uiState.sleepHistory.size, uiState.todayShift) {
                        NetworkUtils.isCompletelyOffline(context)
                    }
                    val zone = remember { ZoneId.systemDefault() }
                    val serviceAliveText = if (diag.serviceLastAliveMillis > 0L) {
                        TimeFormatters.formatDateTimeDisplay(diag.serviceLastAliveMillis, zone)
                    } else {
                        stringResource(R.string.sleep_diag_none)
                    }
                    val lastEvalText = if (diag.lastEvalMillis > 0L && diag.lastEvalCode.isNotBlank()) {
                        "${TimeFormatters.formatDateTimeDisplay(diag.lastEvalMillis, zone)} • ${diag.lastEvalCode} (${diag.lastEvalDetail})"
                    } else {
                        stringResource(R.string.sleep_diag_no_eval)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.sleep_diag_service_line,
                                    serviceAliveText,
                                    stringResource(
                                        if (isOfflineNow) R.string.sleep_diag_net_offline
                                        else R.string.sleep_diag_net_online
                                    )
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.sleep_diag_last_eval_line, lastEvalText),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Auto Shift Rotation Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    stringResource(R.string.settings_auto_rotate_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.settings_auto_rotate_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.autoRotateEnabled,
                            onCheckedChange = { enabled ->
                                val baseShift = if (uiState.todayShift == ShiftType.OFF) {
                                    ShiftType.K1
                                } else {
                                    uiState.todayShift
                                }
                                onUpdateAutoRotation(enabled, uiState.todayDate, baseShift)
                            }
                        )
                    }

                    if (settings.autoRotateEnabled) {
                        Text(
                            text = stringResource(R.string.settings_auto_rotate_start_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShiftType.rotatingOrder.forEach { shift ->
                                val accent = shiftColor(shift)
                                val selected = settings.rotationAnchorShift == shift
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onUpdateAutoRotation(true, uiState.todayDate, shift)
                                    },
                                    label = { Text(stringResource(shift.fullLabelRes)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.copy(alpha = 0.2f),
                                        selectedLabelColor = accent
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_auto_rotate_preview),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.upcoming7DayShifts.forEach { (date, shift) ->
                                val accent = shiftColor(shift)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = TimeFormatters.shortDayOfWeek(context, date),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = stringResource(shift.shortLabelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Bedtime Reminders Per Shift
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            stringResource(R.string.settings_bedtime_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    uiState.nextBedtime?.let { nextInfo ->
                        val nextTimeStr = String.format(
                            "%02d:%02d",
                            nextInfo.triggerAt.hour,
                            nextInfo.triggerAt.minute
                        )
                        val reasonLabel = when (nextInfo.reason) {
                            BedtimeScheduler.REASON_BUFFER_K3 -> stringResource(R.string.bedtime_buffer_k3_label)
                            BedtimeScheduler.REASON_TIGHT_K2_K1 -> stringResource(R.string.bedtime_tight_k2_k1_label)
                            else -> stringResource(nextInfo.shiftType.fullLabelRes)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.settings_bedtime_next_scheduled, nextTimeStr, reasonLabel),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }

                    ShiftType.entries.forEachIndexed { index, shift ->
                        val config = settings.bedtimeFor(shift)
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        }
                        BedtimeShiftRow(
                            shift = shift,
                            config = config,
                            onToggle = { enabled ->
                                onUpdateBedtime(shift, config.copy(enabled = enabled))
                            },
                            onClickTime = { editingBedtimeShift = shift }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    TransitionBedtimeRow(
                        title = stringResource(R.string.bedtime_buffer_k3_label),
                        subtitle = stringResource(R.string.bedtime_buffer_k3_desc),
                        config = settings.bufferK3Bedtime,
                        accent = shiftColor(ShiftType.K3),
                        onToggle = { enabled ->
                            onUpdateBufferK3Bedtime(settings.bufferK3Bedtime.copy(enabled = enabled))
                        },
                        onClickTime = { editingTransitionBedtime = "BUFFER_K3" }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    TransitionBedtimeRow(
                        title = stringResource(R.string.bedtime_tight_k2_k1_label),
                        subtitle = stringResource(R.string.bedtime_tight_k2_k1_desc),
                        config = settings.tightK2ToK1Bedtime,
                        accent = shiftColor(ShiftType.K2),
                        onToggle = { enabled ->
                            onUpdateTightK2ToK1Bedtime(settings.tightK2ToK1Bedtime.copy(enabled = enabled))
                        },
                        onClickTime = { editingTransitionBedtime = "TIGHT_K2_K1" }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                    // Smart Anti-Disturb Mode selector
                    Text(
                        text = stringResource(R.string.bedtime_anti_disturb_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    AntiDisturbOptionRow(
                        title = stringResource(R.string.bedtime_anti_disturb_smart_title),
                        subtitle = stringResource(
                            R.string.bedtime_anti_disturb_smart_desc,
                            settings.bedtimeIdleThresholdMinutes
                        ),
                        selected = settings.bedtimeAntiDisturbMode == BedtimeAntiDisturbMode.SMART_IDLE,
                        onClick = { onUpdateBedtimeAntiDisturbMode(BedtimeAntiDisturbMode.SMART_IDLE) }
                    )

                    if (settings.bedtimeAntiDisturbMode == BedtimeAntiDisturbMode.SMART_IDLE) {
                        Column(
                            modifier = Modifier.padding(start = 36.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.bedtime_idle_minutes_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(10, 15, 20, 30).forEach { mins ->
                                    FilterChip(
                                        selected = settings.bedtimeIdleThresholdMinutes == mins,
                                        onClick = { onUpdateBedtimeIdleThreshold(mins) },
                                        label = { Text(stringResource(R.string.bedtime_minutes_chip, mins)) }
                                    )
                                }
                            }
                        }
                    }

                    AntiDisturbOptionRow(
                        title = stringResource(R.string.bedtime_anti_disturb_screen_on_title),
                        subtitle = stringResource(R.string.bedtime_anti_disturb_screen_on_desc),
                        selected = settings.bedtimeAntiDisturbMode == BedtimeAntiDisturbMode.ONLY_WHEN_SCREEN_ON,
                        onClick = { onUpdateBedtimeAntiDisturbMode(BedtimeAntiDisturbMode.ONLY_WHEN_SCREEN_ON) }
                    )

                    AntiDisturbOptionRow(
                        title = stringResource(R.string.bedtime_anti_disturb_always_title),
                        subtitle = stringResource(R.string.bedtime_anti_disturb_always_desc),
                        selected = settings.bedtimeAntiDisturbMode == BedtimeAntiDisturbMode.ALWAYS,
                        onClick = { onUpdateBedtimeAntiDisturbMode(BedtimeAntiDisturbMode.ALWAYS) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.bedtime_respect_dnd_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.bedtime_respect_dnd_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.bedtimeRespectDnd,
                            onCheckedChange = onUpdateBedtimeRespectDnd
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_good_sleep_notif_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_good_sleep_notif_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.goodSleepNotificationEnabled,
                            onCheckedChange = onUpdateGoodSleepNotification
                        )
                    }
                }
            }
        }

        // 5. Full JSON Backup & Restore Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Backup,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = stringResource(R.string.settings_backup_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val stamp = LocalDateTime.now()
                                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"))
                                exportBackupLauncher.launch("ShiftHealth_Backup_$stamp.json")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.settings_export_json),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                stringResource(R.string.settings_import_json),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    backupStatusText?.let { msg ->
                        val bgColor = if (backupStatusIsError) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                        val fgColor = if (backupStatusIsError) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                        Surface(
                            color = bgColor,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = fgColor,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Permission Checklist & Xiaomi/HyperOS Optimization Guide
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (permissions.allCorePermissionsGranted) gardenColors.success else gardenColors.warning,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                stringResource(R.string.settings_permissions_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_permissions_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    PermissionStatusRow(
                        title = stringResource(R.string.perm_notif_title),
                        subtitle = stringResource(R.string.perm_notif_desc),
                        granted = permissions.postNotificationsGranted,
                        onFix = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionHelper.openNotificationSettings(context)
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    PermissionStatusRow(
                        title = stringResource(R.string.perm_exact_alarm_title),
                        subtitle = stringResource(R.string.perm_exact_alarm_desc),
                        granted = permissions.exactAlarmGranted,
                        onFix = { PermissionHelper.openExactAlarmSettings(context) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                    PermissionStatusRow(
                        title = stringResource(R.string.perm_battery_title),
                        subtitle = stringResource(R.string.perm_battery_desc),
                        granted = permissions.ignoringBatteryOptimizations,
                        onFix = { PermissionHelper.openBatteryOptimizationSettings(context) }
                    )

                    Surface(
                        color = gardenColors.softGreenSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.hyperos_guide_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = stringResource(R.string.hyperos_guide_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { PermissionHelper.openXiaomiAutostartSettings(context) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        stringResource(R.string.hyperos_open_autostart),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                OutlinedButton(
                                    onClick = { PermissionHelper.openAppDetailsSettings(context) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        stringResource(R.string.hyperos_open_app_info),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Private GitHub Gist Sync Card (Android <-> PC Web App via healthy-sync.json)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.gist_sync_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.gist_sync_card_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = gistTokenInput,
                        onValueChange = { gistTokenInput = it },
                        label = { Text(stringResource(R.string.gist_token_label)) },
                        placeholder = { Text("ghp_... (scope: gist)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = gistIdInput,
                        onValueChange = { gistIdInput = it },
                        label = { Text(stringResource(R.string.gist_id_label)) },
                        placeholder = { Text(stringResource(R.string.gist_id_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.gist_auto_sync_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.gist_auto_sync_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.gistSync.autoSyncEnabled,
                            onCheckedChange = onUpdateGistAutoSync
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onUpdateGistSyncConfig(gistTokenInput, gistIdInput)
                                gistStatusIsError = false
                                gistStatusText = context.getString(R.string.gist_config_saved)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.action_save))
                        }

                        FilledTonalButton(
                            enabled = !gistSyncing && gistTokenInput.isNotBlank(),
                            onClick = {
                                onUpdateGistSyncConfig(gistTokenInput, gistIdInput)
                                gistSyncing = true
                                gistStatusText = null
                                onSyncGistNow { res ->
                                    gistSyncing = false
                                    res.onSuccess { info ->
                                        gistIdInput = info.gistId
                                        gistStatusIsError = false
                                        gistStatusText = if (info.createdNewGist) {
                                            context.getString(R.string.gist_sync_created_msg, info.gistId)
                                        } else {
                                            context.getString(R.string.gist_sync_success_msg, info.mergedDaysCount)
                                        }
                                    }.onFailure { err ->
                                        gistStatusIsError = true
                                        gistStatusText = err.localizedMessage ?: "Sync error"
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (gistSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(stringResource(R.string.gist_sync_now_btn))
                        }
                    }

                    if (settings.gistSync.lastSyncMillis > 0L) {
                        val zone = remember { ZoneId.systemDefault() }
                        Text(
                            text = stringResource(
                                R.string.gist_last_sync_label,
                                TimeFormatters.formatDateTimeDisplay(settings.gistSync.lastSyncMillis, zone)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    gistStatusText?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (gistStatusIsError) gardenColors.warning else gardenColors.success
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    editingBedtimeShift?.let { shift ->
        val current = settings.bedtimeFor(shift)
        SimpleTimePickerDialog(
            title = stringResource(R.string.settings_bedtime_dialog_title, stringResource(shift.fullLabelRes)),
            initialHour = current.hour,
            initialMinute = current.minute,
            onDismiss = { editingBedtimeShift = null },
            onConfirm = { h, m ->
                onUpdateBedtime(shift, current.copy(hour = h, minute = m))
                editingBedtimeShift = null
            }
        )
    }

    editingTransitionBedtime?.let { key ->
        val isBuffer = key == "BUFFER_K3"
        val current = if (isBuffer) settings.bufferK3Bedtime else settings.tightK2ToK1Bedtime
        val titleText = stringResource(
            if (isBuffer) R.string.bedtime_buffer_k3_label else R.string.bedtime_tight_k2_k1_label
        )
        SimpleTimePickerDialog(
            title = titleText,
            initialHour = current.hour,
            initialMinute = current.minute,
            onDismiss = { editingTransitionBedtime = null },
            onConfirm = { h, m ->
                val updated = current.copy(hour = h, minute = m)
                if (isBuffer) {
                    onUpdateBufferK3Bedtime(updated)
                } else {
                    onUpdateTightK2ToK1Bedtime(updated)
                }
                editingTransitionBedtime = null
            }
        )
    }
}

@Composable
private fun TransitionBedtimeRow(
    title: String,
    subtitle: String,
    config: BedtimeConfig,
    accent: androidx.compose.ui.graphics.Color,
    onToggle: (Boolean) -> Unit,
    onClickTime: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(
            onClick = onClickTime,
            enabled = config.enabled,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = TimeFormatters.formatClock(config.hour, config.minute),
                style = MaterialTheme.typography.titleSmall
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = config.enabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun AntiDisturbOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BedtimeShiftRow(
    shift: ShiftType,
    config: BedtimeConfig,
    onToggle: (Boolean) -> Unit,
    onClickTime: () -> Unit
) {
    val accent = shiftColor(shift)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(shift.fullLabelRes),
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            Text(
                text = stringResource(shift.bedtimeDescRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(
            onClick = onClickTime,
            enabled = config.enabled,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = TimeFormatters.formatClock(config.hour, config.minute),
                style = MaterialTheme.typography.titleSmall
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = config.enabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    val gardenColors = LocalGardenColors.current
    val statusColor = if (granted) gardenColors.success else gardenColors.warning

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (granted) R.string.perm_status_granted else R.string.perm_status_missing
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!granted) {
            TextButton(onClick = onFix) {
                Text(stringResource(R.string.perm_action_grant), color = MaterialTheme.colorScheme.primary)
            }
        } else {
            TextButton(onClick = onFix) {
                Text(stringResource(R.string.action_open), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ThemeStyleOptionCard(
    title: String,
    subtitle: String,
    isActiveStyle: Boolean,
    selectedMode: ThemeMode,
    lightLabel: String,
    darkLabel: String,
    systemLabel: String,
    accentColor: Color,
    swatchColors: List<Color>,
    iconContent: @Composable (Color) -> Unit,
    onSelectStyle: () -> Unit,
    onSelectMode: (ThemeMode) -> Unit
) {
    val containerColor = if (isActiveStyle) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val borderColor = if (isActiveStyle) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        color = containerColor,
        border = BorderStroke(if (isActiveStyle) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelectStyle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent(accentColor)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isActiveStyle) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.theme_active_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    swatchColors.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(swatch)
                        )
                    }
                }
            }

            // Dedicated 3-button brightness bar for this theme
            val modeOptions = listOf(
                ThemeMode.LIGHT to lightLabel,
                ThemeMode.DARK to darkLabel,
                ThemeMode.SYSTEM to systemLabel
            )
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    modeOptions.forEach { (mode, label) ->
                        val isModeSelected = selectedMode == mode
                        Surface(
                            color = if (isModeSelected) {
                                accentColor.copy(alpha = if (isActiveStyle) 0.22f else 0.16f)
                            } else {
                                Color.Transparent
                            },
                            border = if (isModeSelected) {
                                BorderStroke(1.dp, accentColor.copy(alpha = 0.75f))
                            } else {
                                null
                            },
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { onSelectMode(mode) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = if (isModeSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isModeSelected) {
                                    if (isActiveStyle) MaterialTheme.colorScheme.primary else accentColor
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
