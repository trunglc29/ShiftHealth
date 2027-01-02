package com.shifthealth.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.shifthealth.app.MainActivity
import com.shifthealth.app.R
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.domain.CultivationRealms
import com.shifthealth.app.domain.DisciplineQuote
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.model.WidgetBackgroundStyle
import com.shifthealth.app.ui.theme.resolveIsDarkNonCompose
import com.shifthealth.app.util.AppLanguage
import com.shifthealth.app.util.LocaleHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

object QuoteWidgetUpdater {

    const val ACTION_REFRESH_QUOTE = "com.shifthealth.app.widget.ACTION_REFRESH_QUOTE"
    const val EXTRA_OPEN_QUOTE_ID = "extra_open_quote_id"

    private const val COMPACT_HEIGHT_THRESHOLD_DP = 110
    private const val HIDE_ART_HEIGHT_THRESHOLD_DP = 72
    private const val COMPACT_MAX_CHARS = 95

    private data class WidgetPalette(
        val fillRgb: Int,
        val borderRgb: Int,
        val primaryText: Int,
        val secondaryText: Int,
        val sourceText: Int,
        val badgeText: Int,
        val refreshTint: Int,
        val isTransparent: Boolean = false
    )

    fun triggerAsyncUpdate(context: Context, forceShuffle: Boolean = false) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                updateAllWidgets(appContext, forceShuffle = forceShuffle)
            }
        }
    }

    suspend fun updateAllWidgets(
        context: Context,
        forceShuffle: Boolean = false
    ) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, QuoteWidgetProvider::class.java)
        val ids = appWidgetManager.getAppWidgetIds(component)
        if (ids.isEmpty()) return

        updateWidgetIds(context, appWidgetManager, ids, forceShuffle = forceShuffle)
    }

    suspend fun updateWidgetIds(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
        forceShuffle: Boolean = false
    ) {
        if (appWidgetIds.isEmpty()) return
        val app = context.applicationContext as? ShiftHealthApplication ?: return
        val prefsRepo = app.container.preferencesRepository
        val repo = app.container.repository
        val settings = prefsRepo.getUserSettings()
        val locContext = LocaleHelper.localizedContext(context)
        val appLanguage = LocaleHelper.getCurrentLanguage(locContext)
        val effectiveQuoteLanguage = DisciplineQuoteRepository.resolveEffectiveLanguage(
            mode = settings.quoteLanguage,
            appLanguage = appLanguage
        )

        val today = LocalDate.now()
        val todayIso = today.toString()
        val todayShift = runCatching { repo.getResolvedShiftForDate(today) }
            .getOrDefault(settings.rotationAnchorShift)
        val resolvedIsDark = resolveIsDarkNonCompose(
            context = context,
            themeMode = settings.activeThemeMode,
            autoDarkOnK3OrSleep = settings.autoDarkOnK3OrSleep,
            todayShift = todayShift
        )

        val (savedQuoteId, savedQuoteDate) = prefsRepo.getWidgetQuoteState()

        val baseQuote: DisciplineQuote = when {
            forceShuffle -> {
                val picked = DisciplineQuoteRepository.randomQuote(excludingId = savedQuoteId.ifBlank { null })
                prefsRepo.saveWidgetQuoteState(picked.id, todayIso)
                picked
            }
            savedQuoteDate == todayIso && savedQuoteId.isNotBlank() -> {
                DisciplineQuoteRepository.findById(savedQuoteId)
                    ?: DisciplineQuoteRepository.quoteOfTheDay().also {
                        prefsRepo.saveWidgetQuoteState(it.id, todayIso)
                    }
            }
            else -> {
                val daily = DisciplineQuoteRepository.quoteOfTheDay()
                prefsRepo.saveWidgetQuoteState(daily.id, todayIso)
                daily
            }
        }

        val currentGardenDays: Long = if (settings.currentStreakStartTimeMillis > 0L) {
            ((System.currentTimeMillis() - settings.currentStreakStartTimeMillis).coerceAtLeast(0L)) / 86_400_000L
        } else {
            0L
        }

        val totalGoodSleeps = runCatching {
            repo.getAllSleepSessions().count { it.isConfirmed && it.isGoodSleep }
        }.getOrDefault(0)
        val bestHistoricalDays = runCatching {
            (repo.getAllDisciplineStreaks().maxOfOrNull { it.durationMillis } ?: 0L) / 86_400_000L
        }.getOrDefault(0L)

        val stageLabel = resolveStaticStageLabel(
            locContext = locContext,
            themeStyle = settings.themeStyle,
            cultivationTrackMode = settings.cultivationTrackMode,
            completeDays = currentGardenDays,
            totalGoodSleeps = totalGoodSleeps,
            totalWorkoutsDone = settings.completedWorkoutDates.size,
            bestHistoricalDays = bestHistoricalDays
        )

        for (widgetId in appWidgetIds) {
            val options: Bundle = appWidgetManager.getAppWidgetOptions(widgetId)
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
                .coerceAtLeast(140)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120)
                .coerceAtLeast(48)
            val isCompact = minHeightDp < COMPACT_HEIGHT_THRESHOLD_DP

            val displayQuote = if (isCompact) {
                val primaryLen = baseQuote.text(effectiveQuoteLanguage).length
                val fitsCompact = if (effectiveQuoteLanguage == AppLanguage.ZH) {
                    primaryLen <= 46
                } else {
                    primaryLen <= COMPACT_MAX_CHARS
                }
                if (fitsCompact) {
                    baseQuote
                } else {
                    DisciplineQuoteRepository.shortQuoteForCompactWidget(
                        language = effectiveQuoteLanguage,
                        maxChars = COMPACT_MAX_CHARS,
                        excludingId = if (forceShuffle) savedQuoteId.ifBlank { null } else null
                    )
                }
            } else {
                baseQuote
            }

            val views = buildRemoteViews(
                context = context,
                locContext = locContext,
                widgetId = widgetId,
                quote = displayQuote,
                appLanguage = appLanguage,
                effectiveQuoteLanguage = effectiveQuoteLanguage,
                showTranslationSetting = settings.showQuoteTranslation,
                isCompact = isCompact,
                themeStyle = settings.themeStyle,
                appIsDark = resolvedIsDark,
                style = settings.widgetSettings.style,
                opacityPercent = settings.widgetSettings.opacityPercent,
                showGardenDays = settings.widgetSettings.showGardenDays,
                gardenDays = currentGardenDays,
                stageLabel = stageLabel,
                widthDp = minWidthDp,
                heightDp = minHeightDp
            )

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    private fun resolveStaticStageLabel(
        locContext: Context,
        themeStyle: ThemeStyle,
        cultivationTrackMode: CultivationTrackMode,
        completeDays: Long,
        totalGoodSleeps: Int,
        totalWorkoutsDone: Int,
        bestHistoricalDays: Long
    ): String {
        return when (themeStyle) {
            ThemeStyle.NATURE -> {
                val titleRes = when {
                    completeDays <= 2L -> R.string.plant_stage_0_title
                    completeDays <= 6L -> R.string.plant_stage_1_title
                    completeDays <= 13L -> R.string.plant_stage_2_title
                    completeDays <= 29L -> R.string.plant_stage_3_title
                    completeDays <= 59L -> R.string.plant_stage_4_title
                    completeDays <= 89L -> R.string.plant_stage_5_title
                    completeDays <= 179L -> R.string.plant_stage_6_title
                    completeDays <= 364L -> R.string.plant_stage_7_title
                    else -> R.string.plant_stage_8_title
                }
                locContext.getString(titleRes)
            }
            ThemeStyle.WARRIOR -> {
                val titleRes = when {
                    completeDays <= 2L -> R.string.warrior_stage_0_title
                    completeDays <= 6L -> R.string.warrior_stage_1_title
                    completeDays <= 13L -> R.string.warrior_stage_2_title
                    completeDays <= 29L -> R.string.warrior_stage_3_title
                    completeDays <= 59L -> R.string.warrior_stage_4_title
                    completeDays <= 89L -> R.string.warrior_stage_5_title
                    completeDays <= 179L -> R.string.warrior_stage_6_title
                    completeDays <= 364L -> R.string.warrior_stage_7_title
                    else -> R.string.warrior_stage_8_title
                }
                locContext.getString(titleRes)
            }
            ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> {
                if (cultivationTrackMode == CultivationTrackMode.IMMORTAL_DAO) {
                    val pts = CultivationRealms.computeHealthCultivationPoints(
                        currentCompleteDays = completeDays,
                        totalGoodSleeps = totalGoodSleeps,
                        totalWorkoutsDone = totalWorkoutsDone,
                        bestHistoricalCompleteDays = bestHistoricalDays
                    )
                    val realm = CultivationRealms.immortalRealmForPoints(pts)
                    val base = locContext.getString(realm.nameRes)
                    if (realm.qiStarLevel != null) {
                        locContext.getString(R.string.rtoc_qi_star_format, base, realm.qiStarLevel)
                    } else {
                        base
                    }
                } else {
                    val realm = CultivationRealms.martialRealmForDays(completeDays)
                    locContext.getString(realm.nameRes)
                }
            }
            ThemeStyle.FIRE -> {
                val titleRes = when {
                    completeDays <= 2L -> R.string.fire_stage_0_title
                    completeDays <= 6L -> R.string.fire_stage_1_title
                    completeDays <= 13L -> R.string.fire_stage_2_title
                    completeDays <= 29L -> R.string.fire_stage_3_title
                    completeDays <= 59L -> R.string.fire_stage_4_title
                    completeDays <= 89L -> R.string.fire_stage_5_title
                    completeDays <= 179L -> R.string.fire_stage_6_title
                    completeDays <= 364L -> R.string.fire_stage_7_title
                    else -> R.string.fire_stage_8_title
                }
                locContext.getString(titleRes)
            }
        }
    }

    private fun resolveWidgetPalette(
        style: WidgetBackgroundStyle,
        themeStyle: ThemeStyle,
        appIsDark: Boolean,
        opacityPercent: Int
    ): WidgetPalette {
        val highOpacity = opacityPercent >= 30
        return when (style) {
            WidgetBackgroundStyle.TRANSPARENT -> WidgetPalette(
                fillRgb = Color.TRANSPARENT,
                borderRgb = Color.TRANSPARENT,
                primaryText = Color.WHITE,
                secondaryText = Color.parseColor("#EBEBEB"),
                sourceText = Color.parseColor("#F2F2F2"),
                badgeText = Color.parseColor("#8EE3AA"),
                refreshTint = Color.parseColor("#F2F2F2"),
                isTransparent = true
            )
            WidgetBackgroundStyle.AUTO_THEME -> when (themeStyle) {
                ThemeStyle.NATURE -> if (appIsDark) {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#21362B"),
                        borderRgb = Color.parseColor("#385747"),
                        primaryText = Color.parseColor("#EDF3EB"),
                        secondaryText = Color.parseColor("#A7C0B0"),
                        sourceText = Color.parseColor("#E5BE67"),
                        badgeText = Color.parseColor("#72C496"),
                        refreshTint = Color.parseColor("#EDF3EB")
                    )
                } else {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#FFFFFF"),
                        borderRgb = Color.parseColor("#D5E4CE"),
                        primaryText = if (highOpacity) Color.parseColor("#223026") else Color.WHITE,
                        secondaryText = if (highOpacity) Color.parseColor("#586B5D") else Color.parseColor("#EBEBEB"),
                        sourceText = if (highOpacity) Color.parseColor("#2E7D52") else Color.parseColor("#DAF0E2"),
                        badgeText = if (highOpacity) Color.parseColor("#2E7D52") else Color.parseColor("#72C496"),
                        refreshTint = if (highOpacity) Color.parseColor("#2E7D52") else Color.WHITE
                    )
                }
                ThemeStyle.WARRIOR -> if (appIsDark) {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#301B1E"),
                        borderRgb = Color.parseColor("#573338"),
                        primaryText = Color.parseColor("#F6ECEA"),
                        secondaryText = Color.parseColor("#C4AAA7"),
                        sourceText = Color.parseColor("#E5A94C"),
                        badgeText = Color.parseColor("#E04844"),
                        refreshTint = Color.parseColor("#F6ECEA")
                    )
                } else {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#FFFFFF"),
                        borderRgb = Color.parseColor("#E5CFC9"),
                        primaryText = if (highOpacity) Color.parseColor("#2C1919") else Color.WHITE,
                        secondaryText = if (highOpacity) Color.parseColor("#6E5252") else Color.parseColor("#EBEBEB"),
                        sourceText = if (highOpacity) Color.parseColor("#A86F24") else Color.parseColor("#FCE8C8"),
                        badgeText = if (highOpacity) Color.parseColor("#B71C1C") else Color.parseColor("#E5A94C"),
                        refreshTint = if (highOpacity) Color.parseColor("#B71C1C") else Color.WHITE
                    )
                }
                ThemeStyle.RTOC -> if (appIsDark) {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#2D2833"),
                        borderRgb = Color.parseColor("#5A5066"),
                        primaryText = Color.parseColor("#F4EFE6"),
                        secondaryText = Color.parseColor("#C5BCC9"),
                        sourceText = Color.parseColor("#E0857C"),
                        badgeText = Color.parseColor("#8CC4A3"),
                        refreshTint = Color.parseColor("#F4EFE6")
                    )
                } else {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#FFFDF8"),
                        borderRgb = Color.parseColor("#D5D2C4"),
                        primaryText = if (highOpacity) Color.parseColor("#262420") else Color.WHITE,
                        secondaryText = if (highOpacity) Color.parseColor("#5E5A51") else Color.parseColor("#EBEBEB"),
                        sourceText = if (highOpacity) Color.parseColor("#B3534A") else Color.parseColor("#F7DFDC"),
                        badgeText = if (highOpacity) Color.parseColor("#3B6E57") else Color.parseColor("#8CC4A3"),
                        refreshTint = if (highOpacity) Color.parseColor("#3B6E57") else Color.WHITE
                    )
                }
                ThemeStyle.CULTIVATION -> if (appIsDark) {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#2E2336"),
                        borderRgb = Color.parseColor("#503F5C"),
                        primaryText = Color.parseColor("#F2EDE6"),
                        secondaryText = Color.parseColor("#B8ACBF"),
                        sourceText = Color.parseColor("#D6A85C"),
                        badgeText = Color.parseColor("#66B58B"),
                        refreshTint = Color.parseColor("#F2EDE6")
                    )
                } else {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#FFFFFF"),
                        borderRgb = Color.parseColor("#DCD8C8"),
                        primaryText = if (highOpacity) Color.parseColor("#26241E") else Color.WHITE,
                        secondaryText = if (highOpacity) Color.parseColor("#635E52") else Color.parseColor("#EBEBEB"),
                        sourceText = if (highOpacity) Color.parseColor("#C68B2C") else Color.parseColor("#FBF0D9"),
                        badgeText = if (highOpacity) Color.parseColor("#2C7A5B") else Color.parseColor("#66B58B"),
                        refreshTint = if (highOpacity) Color.parseColor("#2C7A5B") else Color.WHITE
                    )
                }
                ThemeStyle.FIRE -> if (appIsDark) {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#312731"),
                        borderRgb = Color.parseColor("#634E61"),
                        primaryText = Color.parseColor("#FFF5F7"),
                        secondaryText = Color.parseColor("#DFC8D2"),
                        sourceText = Color.parseColor("#FFB35C"),
                        badgeText = Color.parseColor("#FF7268"),
                        refreshTint = Color.parseColor("#FFF5F7")
                    )
                } else {
                    WidgetPalette(
                        fillRgb = Color.parseColor("#FFFFFF"),
                        borderRgb = Color.parseColor("#F2CFC6"),
                        primaryText = if (highOpacity) Color.parseColor("#331B19") else Color.WHITE,
                        secondaryText = if (highOpacity) Color.parseColor("#78524E") else Color.parseColor("#EBEBEB"),
                        sourceText = if (highOpacity) Color.parseColor("#E86F82") else Color.parseColor("#FFE3E8"),
                        badgeText = if (highOpacity) Color.parseColor("#D9483B") else Color.parseColor("#FFA447"),
                        refreshTint = if (highOpacity) Color.parseColor("#D9483B") else Color.WHITE
                    )
                }
            }
            WidgetBackgroundStyle.LIGHT_GARDEN -> WidgetPalette(
                fillRgb = Color.parseColor("#F4F7F0"),
                borderRgb = Color.parseColor("#D5E4CE"),
                primaryText = if (highOpacity) Color.parseColor("#223026") else Color.WHITE,
                secondaryText = if (highOpacity) Color.parseColor("#586B5D") else Color.parseColor("#EBEBEB"),
                sourceText = if (highOpacity) Color.parseColor("#2E7D52") else Color.parseColor("#DAF0E2"),
                badgeText = if (highOpacity) Color.parseColor("#2E7D52") else Color.parseColor("#72C496"),
                refreshTint = if (highOpacity) Color.parseColor("#2E7D52") else Color.WHITE
            )
            WidgetBackgroundStyle.WARRIOR_RED -> WidgetPalette(
                fillRgb = Color.parseColor("#301B1E"),
                borderRgb = Color.parseColor("#573338"),
                primaryText = Color.parseColor("#F6ECEA"),
                secondaryText = Color.parseColor("#C4AAA7"),
                sourceText = Color.parseColor("#E5A94C"),
                badgeText = Color.parseColor("#E04844"),
                refreshTint = Color.parseColor("#F6ECEA")
            )
            WidgetBackgroundStyle.RTOC_INK -> WidgetPalette(
                fillRgb = Color.parseColor("#F6F2E8"),
                borderRgb = Color.parseColor("#D5D2C4"),
                primaryText = if (highOpacity) Color.parseColor("#262420") else Color.WHITE,
                secondaryText = if (highOpacity) Color.parseColor("#5E5A51") else Color.parseColor("#EBEBEB"),
                sourceText = if (highOpacity) Color.parseColor("#B3534A") else Color.parseColor("#F7DFDC"),
                badgeText = if (highOpacity) Color.parseColor("#3B6E57") else Color.parseColor("#8CC4A3"),
                refreshTint = if (highOpacity) Color.parseColor("#3B6E57") else Color.WHITE
            )
            WidgetBackgroundStyle.CULTIVATION_STAR -> WidgetPalette(
                fillRgb = Color.parseColor("#2E2336"),
                borderRgb = Color.parseColor("#503F5C"),
                primaryText = Color.parseColor("#F2EDE6"),
                secondaryText = Color.parseColor("#B8ACBF"),
                sourceText = Color.parseColor("#D6A85C"),
                badgeText = Color.parseColor("#66B58B"),
                refreshTint = Color.parseColor("#F2EDE6")
            )
            WidgetBackgroundStyle.FIRE_FLAME -> WidgetPalette(
                fillRgb = Color.parseColor("#312731"),
                borderRgb = Color.parseColor("#634E61"),
                primaryText = Color.parseColor("#FFF5F7"),
                secondaryText = Color.parseColor("#DFC8D2"),
                sourceText = Color.parseColor("#FFB35C"),
                badgeText = Color.parseColor("#FF7268"),
                refreshTint = Color.parseColor("#FFF5F7")
            )
            WidgetBackgroundStyle.DARK_GLASS -> WidgetPalette(
                fillRgb = Color.parseColor("#21362B"),
                borderRgb = Color.parseColor("#385747"),
                primaryText = Color.parseColor("#EDF3EB"),
                secondaryText = Color.parseColor("#A7C0B0"),
                sourceText = Color.parseColor("#E5BE67"),
                badgeText = Color.parseColor("#72C496"),
                refreshTint = Color.parseColor("#EDF3EB")
            )
        }
    }

    private fun buildRemoteViews(
        context: Context,
        locContext: Context,
        widgetId: Int,
        quote: DisciplineQuote,
        appLanguage: AppLanguage,
        effectiveQuoteLanguage: AppLanguage,
        showTranslationSetting: Boolean,
        isCompact: Boolean,
        themeStyle: ThemeStyle,
        appIsDark: Boolean,
        style: WidgetBackgroundStyle,
        opacityPercent: Int,
        showGardenDays: Boolean,
        gardenDays: Long,
        stageLabel: String,
        widthDp: Int,
        heightDp: Int
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_quote)

        val palette = resolveWidgetPalette(
            style = style,
            themeStyle = themeStyle,
            appIsDark = appIsDark,
            opacityPercent = opacityPercent
        )

        val bgBitmap = renderBackgroundBitmap(
            context = context,
            palette = palette,
            opacityPercent = opacityPercent,
            widthDp = widthDp,
            heightDp = heightDp
        )
        views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

        // 100% static subject/realm artwork synced to active Quad-Skin (zero animation)
        val visualSkin = when (style) {
            WidgetBackgroundStyle.WARRIOR_RED -> ThemeStyle.WARRIOR
            WidgetBackgroundStyle.RTOC_INK -> ThemeStyle.RTOC
            WidgetBackgroundStyle.CULTIVATION_STAR -> ThemeStyle.CULTIVATION
            WidgetBackgroundStyle.FIRE_FLAME -> ThemeStyle.FIRE
            else -> themeStyle
        }
        val artIsDark = when (style) {
            WidgetBackgroundStyle.LIGHT_GARDEN,
            WidgetBackgroundStyle.RTOC_INK -> false
            WidgetBackgroundStyle.DARK_GLASS,
            WidgetBackgroundStyle.WARRIOR_RED,
            WidgetBackgroundStyle.CULTIVATION_STAR,
            WidgetBackgroundStyle.FIRE_FLAME -> true
            else -> appIsDark
        }
        if (heightDp >= HIDE_ART_HEIGHT_THRESHOLD_DP) {
            views.setViewVisibility(R.id.widget_skin_art, View.VISIBLE)
            val artBitmap = renderStaticSkinArtBitmap(
                context = context,
                skin = visualSkin,
                isDark = artIsDark
            )
            views.setImageViewBitmap(R.id.widget_skin_art, artBitmap)
        } else {
            views.setViewVisibility(R.id.widget_skin_art, View.GONE)
        }

        val primaryQuoteText = "\u201C${quote.text(effectiveQuoteLanguage)}\u201D"
        val sourceText = "\u2014 ${quote.source(effectiveQuoteLanguage)}"

        views.setTextViewText(R.id.widget_quote_text, primaryQuoteText)
        views.setTextColor(R.id.widget_quote_text, palette.primaryText)

        views.setTextViewText(R.id.widget_quote_source, sourceText)
        views.setTextColor(R.id.widget_quote_source, palette.sourceText)

        val shouldShowTranslation = !isCompact &&
            showTranslationSetting &&
            effectiveQuoteLanguage != appLanguage
        if (shouldShowTranslation) {
            views.setViewVisibility(R.id.widget_quote_translation, View.VISIBLE)
            views.setTextViewText(R.id.widget_quote_translation, quote.text(appLanguage))
            views.setTextColor(R.id.widget_quote_translation, palette.secondaryText)
        } else {
            views.setViewVisibility(R.id.widget_quote_translation, View.GONE)
        }

        if (showGardenDays) {
            views.setViewVisibility(R.id.widget_garden_days, View.VISIBLE)
            val daysText = locContext.getString(R.string.widget_garden_days_badge, gardenDays.toInt())
            val badgeText = "$daysText \u2022 $stageLabel"
            views.setTextViewText(R.id.widget_garden_days, badgeText)
            views.setTextColor(R.id.widget_garden_days, palette.badgeText)
        } else {
            views.setViewVisibility(R.id.widget_garden_days, View.GONE)
        }

        views.setInt(R.id.widget_btn_refresh, "setColorFilter", palette.refreshTint)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.shifthealth.app.ACTION_OPEN_QUOTE_$widgetId"
            putExtra(EXTRA_OPEN_QUOTE_ID, quote.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            3000 + widgetId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_content_container, openPendingIntent)

        val refreshIntent = Intent(context, QuoteWidgetProvider::class.java).apply {
            action = ACTION_REFRESH_QUOTE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            4000 + widgetId,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPendingIntent)

        return views
    }

    private fun renderBackgroundBitmap(
        context: Context,
        palette: WidgetPalette,
        opacityPercent: Int,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        val scale = if (widthDp * density > 720f) 720f / (widthDp * density) else 1f
        val pxW = (widthDp * density * scale).toInt().coerceIn(160, 720)
        val pxH = (heightDp * density * scale).toInt().coerceIn(64, 480)
        val cornerPx = 20f * density * scale
        val strokePx = 1.2f * density * scale

        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        if (palette.isTransparent) {
            return bitmap
        }

        val canvas = Canvas(bitmap)
        val rect = RectF(strokePx, strokePx, pxW - strokePx, pxH - strokePx)
        val clampedPercent = opacityPercent.coerceIn(0, 100)
        val fillAlpha = (clampedPercent * 255) / 100

        if (fillAlpha > 0) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(
                    fillAlpha,
                    Color.red(palette.fillRgb),
                    Color.green(palette.fillRgb),
                    Color.blue(palette.fillRgb)
                )
            }
            canvas.drawRoundRect(rect, cornerPx, cornerPx, fillPaint)
        }

        val borderAlpha = ((clampedPercent * 1.4f).toInt().coerceIn(40, 210))
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = Color.argb(
                borderAlpha,
                Color.red(palette.borderRgb),
                Color.green(palette.borderRgb),
                Color.blue(palette.borderRgb)
            )
        }
        canvas.drawRoundRect(rect, cornerPx, cornerPx, borderPaint)

        return bitmap
    }

    /**
     * Renders a crisp 100% static miniature emblem/scene Bitmap (120x120px) representing the active
     * skin (NATURE / WARRIOR / CULTIVATION) in Light or Dark palette. Zero animation, ultra-low memory.
     */
    private fun renderStaticSkinArtBitmap(
        context: Context,
        skin: ThemeStyle,
        isDark: Boolean
    ): Bitmap {
        val sizePx = (48f * context.resources.displayMetrics.density).toInt().coerceIn(96, 144)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = sizePx.toFloat()
        val h = sizePx.toFloat()
        val corner = w * 0.24f
        val rect = RectF(1f, 1f, w - 1f, h - 1f)

        val clipPath = Path().apply {
            addRoundRect(rect, corner, corner, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (skin) {
            ThemeStyle.NATURE -> {
                val skyTop = if (isDark) Color.parseColor("#1A2E24") else Color.parseColor("#E6F4E4")
                val skyBot = if (isDark) Color.parseColor("#253F31") else Color.parseColor("#FFF8E5")
                paint.shader = LinearGradient(0f, 0f, 0f, h, skyTop, skyBot, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Hill
                paint.color = if (isDark) Color.parseColor("#233E2F") else Color.parseColor("#A1DAAC")
                canvas.drawOval(RectF(-w * 0.2f, h * 0.66f, w * 1.2f, h * 1.25f), paint)

                // Sun or Moon
                paint.color = if (isDark) Color.parseColor("#E5BE67") else Color.parseColor("#FFE082")
                canvas.drawCircle(w * 0.76f, h * 0.24f, w * 0.11f, paint)

                // Stylized tree trunk & canopy
                paint.color = if (isDark) Color.parseColor("#7B6756") else Color.parseColor("#8C6E58")
                paint.strokeWidth = w * 0.08f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(w * 0.50f, h * 0.78f, w * 0.50f, h * 0.44f, paint)

                paint.color = if (isDark) Color.parseColor("#72C496") else Color.parseColor("#2E7D52")
                canvas.drawCircle(w * 0.50f, h * 0.40f, w * 0.22f, paint)
                paint.color = if (isDark) Color.parseColor("#E5BE67") else Color.parseColor("#F497B0")
                canvas.drawCircle(w * 0.42f, h * 0.36f, w * 0.055f, paint)
                paint.color = if (isDark) Color.parseColor("#E598A8") else Color.parseColor("#EF8585")
                canvas.drawCircle(w * 0.58f, h * 0.43f, w * 0.05f, paint)
            }
            ThemeStyle.WARRIOR -> {
                val skyTop = if (isDark) Color.parseColor("#2B1418") else Color.parseColor("#FCE9E0")
                val skyBot = if (isDark) Color.parseColor("#471A1F") else Color.parseColor("#F4C8B8")
                paint.shader = LinearGradient(0f, 0f, 0f, h, skyTop, skyBot, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Blood moon / Dawn sun
                paint.color = if (isDark) Color.parseColor("#C64848") else Color.parseColor("#D84315")
                canvas.drawCircle(w * 0.74f, h * 0.25f, w * 0.13f, paint)

                // Jagged rocky ridge
                val ridge = Path().apply {
                    moveTo(0f, h * 0.76f)
                    lineTo(w * 0.28f, h * 0.66f)
                    lineTo(w * 0.58f, h * 0.72f)
                    lineTo(w * 0.84f, h * 0.64f)
                    lineTo(w, h * 0.74f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                paint.color = if (isDark) Color.parseColor("#3B2226") else Color.parseColor("#6F4D47")
                canvas.drawPath(ridge, paint)

                // Slanted East Asian Dao Sword & Crimson Banner
                paint.color = Color.parseColor("#E5A94C")
                paint.strokeWidth = w * 0.06f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(w * 0.34f, h * 0.74f, w * 0.34f, h * 0.24f, paint)
                val flag = Path().apply {
                    moveTo(w * 0.36f, h * 0.26f)
                    lineTo(w * 0.66f, h * 0.32f)
                    lineTo(w * 0.60f, h * 0.42f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.36f, h * 0.52f)
                    close()
                }
                paint.color = if (isDark) Color.parseColor("#E04844") else Color.parseColor("#B71C1C")
                canvas.drawPath(flag, paint)

                // Diagonal steel blade
                paint.color = Color.parseColor("#ECE6E8")
                paint.strokeWidth = w * 0.055f
                canvas.drawLine(w * 0.64f, h * 0.74f, w * 0.78f, h * 0.42f, paint)
            }
            ThemeStyle.RTOC -> {
                val skyTop = if (isDark) Color.parseColor("#241E2A") else Color.parseColor("#F6F2E8")
                val skyBot = if (isDark) Color.parseColor("#392F45") else Color.parseColor("#E5EFE6")
                paint.shader = LinearGradient(0f, 0f, 0f, h, skyTop, skyBot, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Sumi-e ink brush ring + vermilion seal accent
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = w * 0.08f
                paint.strokeCap = Paint.Cap.ROUND
                paint.color = if (isDark) Color.parseColor("#8CC4A3") else Color.parseColor("#3B6E57")
                canvas.drawArc(RectF(w * 0.18f, h * 0.18f, w * 0.82f, h * 0.82f), 25f, 305f, false, paint)

                // Tiny square vermilion calligraphy seal stamp
                paint.style = Paint.Style.FILL
                paint.color = if (isDark) Color.parseColor("#E0857C") else Color.parseColor("#B3534A")
                canvas.drawRoundRect(RectF(w * 0.54f, h * 0.52f, w * 0.72f, h * 0.70f), w * 0.04f, w * 0.04f, paint)
            }
            ThemeStyle.CULTIVATION -> {
                val skyTop = if (isDark) Color.parseColor("#281D31") else Color.parseColor("#F7F1E1")
                val skyBot = if (isDark) Color.parseColor("#3E293B") else Color.parseColor("#E8F2E8")
                paint.shader = LinearGradient(0f, 0f, 0f, h, skyTop, skyBot, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Ethereal Tu Di peak silhouette (plum/jade, zero blue)
                val peak = Path().apply {
                    moveTo(0f, h * 0.80f)
                    lineTo(w * 0.34f, h * 0.44f)
                    lineTo(w * 0.58f, h * 0.64f)
                    lineTo(w * 0.82f, h * 0.48f)
                    lineTo(w, h * 0.76f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                paint.color = if (isDark) Color.parseColor("#392C42") else Color.parseColor("#A7C8B7")
                canvas.drawPath(peak, paint)

                // Jade Ring & Golden 4-point Seal
                paint.color = if (isDark) Color.parseColor("#66B58B") else Color.parseColor("#2C7A5B")
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = w * 0.045f
                canvas.drawCircle(w * 0.50f, h * 0.44f, w * 0.24f, paint)

                paint.style = Paint.Style.FILL
                paint.color = if (isDark) Color.parseColor("#D6A85C") else Color.parseColor("#C68B2C")
                val cx = w * 0.50f
                val cy = h * 0.44f
                val sr = w * 0.17f
                val ir = sr * 0.32f
                val star = Path().apply {
                    moveTo(cx, cy - sr)
                    lineTo(cx + ir, cy - ir)
                    lineTo(cx + sr, cy)
                    lineTo(cx + ir, cy + ir)
                    lineTo(cx, cy + sr)
                    lineTo(cx - ir, cy + ir)
                    lineTo(cx - sr, cy)
                    lineTo(cx - ir, cy - ir)
                    close()
                }
                canvas.drawPath(star, paint)
            }
            ThemeStyle.FIRE -> {
                val skyTop = if (isDark) Color.parseColor("#322436") else Color.parseColor("#FFE2D6")
                val skyBot = if (isDark) Color.parseColor("#69384F") else Color.parseColor("#FFF1DE")
                paint.shader = LinearGradient(0f, 0f, 0f, h, skyTop, skyBot, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                // Warm rose-plum twilight hill silhouette (zero brown)
                paint.color = if (isDark) Color.parseColor("#4E2F45") else Color.parseColor("#F4B8A8")
                canvas.drawOval(RectF(-w * 0.25f, h * 0.62f, w * 1.25f, h * 1.22f), paint)

                // Warm sunset orb / peach moon
                paint.color = if (isDark) Color.parseColor("#FFDFC4") else Color.parseColor("#FFC57A")
                canvas.drawCircle(w * 0.76f, h * 0.24f, w * 0.10f, paint)

                // Slate-plum hearth logs (zero muddy brown)
                paint.color = if (isDark) Color.parseColor("#543A4B") else Color.parseColor("#8C4E40")
                paint.strokeWidth = w * 0.085f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(w * 0.28f, h * 0.80f, w * 0.72f, h * 0.72f, paint)
                canvas.drawLine(w * 0.28f, h * 0.72f, w * 0.72f, h * 0.80f, paint)

                // Layered coral-rose & golden-peach static flame
                paint.style = Paint.Style.FILL
                val outerFlame = Path().apply {
                    moveTo(w * 0.50f, h * 0.24f)
                    cubicTo(w * 0.74f, h * 0.44f, w * 0.76f, h * 0.70f, w * 0.50f, h * 0.76f)
                    cubicTo(w * 0.24f, h * 0.70f, w * 0.26f, h * 0.44f, w * 0.50f, h * 0.24f)
                    close()
                }
                paint.color = if (isDark) Color.parseColor("#FF7268") else Color.parseColor("#D9483B")
                canvas.drawPath(outerFlame, paint)

                val innerFlame = Path().apply {
                    moveTo(w * 0.50f, h * 0.42f)
                    cubicTo(w * 0.64f, h * 0.54f, w * 0.64f, h * 0.70f, w * 0.50f, h * 0.75f)
                    cubicTo(w * 0.36f, h * 0.70f, w * 0.36f, h * 0.54f, w * 0.50f, h * 0.42f)
                    close()
                }
                paint.color = Color.parseColor("#FFB35C")
                canvas.drawPath(innerFlame, paint)
                paint.color = Color.parseColor("#FFF0DC")
                canvas.drawCircle(w * 0.50f, h * 0.64f, w * 0.08f, paint)
            }
        }

        canvas.restore()

        // Crisp subtle frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = when (skin) {
                ThemeStyle.NATURE -> if (isDark) Color.parseColor("#72C496") else Color.parseColor("#2E7D52")
                ThemeStyle.WARRIOR -> if (isDark) Color.parseColor("#E5A94C") else Color.parseColor("#B71C1C")
                ThemeStyle.RTOC -> if (isDark) Color.parseColor("#8CC4A3") else Color.parseColor("#3B6E57")
                ThemeStyle.CULTIVATION -> if (isDark) Color.parseColor("#D6A85C") else Color.parseColor("#2C7A5B")
                ThemeStyle.FIRE -> if (isDark) Color.parseColor("#FF7268") else Color.parseColor("#D9483B")
            }
            alpha = 150
        }
        canvas.drawRoundRect(rect, corner, corner, borderPaint)

        return bitmap
    }
}
