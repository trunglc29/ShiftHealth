package com.shifthealth.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.shifthealth.app.MainActivity
import com.shifthealth.app.R
import com.shifthealth.app.ShiftHealthApplication
import com.shifthealth.app.domain.DisciplineQuote
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.model.WidgetBackgroundStyle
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
    private const val COMPACT_MAX_CHARS = 95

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
        val settings = prefsRepo.getUserSettings()
        val locContext = LocaleHelper.localizedContext(context)
        val appLanguage = LocaleHelper.getCurrentLanguage(locContext)
        val effectiveQuoteLanguage = DisciplineQuoteRepository.resolveEffectiveLanguage(
            mode = settings.quoteLanguage,
            appLanguage = appLanguage
        )

        val todayIso = LocalDate.now().toString()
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
                style = settings.widgetSettings.style,
                opacityPercent = settings.widgetSettings.opacityPercent,
                showGardenDays = settings.widgetSettings.showGardenDays,
                gardenDays = currentGardenDays,
                widthDp = minWidthDp,
                heightDp = minHeightDp
            )

            appWidgetManager.updateAppWidget(widgetId, views)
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
        style: WidgetBackgroundStyle,
        opacityPercent: Int,
        showGardenDays: Boolean,
        gardenDays: Long,
        widthDp: Int,
        heightDp: Int
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_quote)

        // Render rounded-corner glass/light/transparent background bitmap
        val bgBitmap = renderBackgroundBitmap(
            context = context,
            style = style,
            opacityPercent = opacityPercent,
            widthDp = widthDp,
            heightDp = heightDp
        )
        views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)

        // Text colors tuned for high readability across styles
        val isLightReadable = style == WidgetBackgroundStyle.LIGHT_GARDEN && opacityPercent >= 30
        val isWarriorRed = style == WidgetBackgroundStyle.WARRIOR_RED
        val primaryTextColor = when {
            isLightReadable -> Color.parseColor("#1E2D24")
            isWarriorRed -> Color.parseColor("#F5ECEA")
            style == WidgetBackgroundStyle.TRANSPARENT -> Color.WHITE
            else -> Color.parseColor("#F5F2EB")
        }
        val secondaryTextColor = when {
            isLightReadable -> Color.parseColor("#475E50")
            isWarriorRed -> Color.parseColor("#D8C2BF")
            style == WidgetBackgroundStyle.TRANSPARENT -> Color.parseColor("#EBEBEB")
            else -> Color.parseColor("#D6DDD4")
        }
        val sourceTextColor = when {
            isLightReadable -> Color.parseColor("#2F7D4C")
            isWarriorRed -> Color.parseColor("#E5A94C")
            style == WidgetBackgroundStyle.TRANSPARENT -> Color.parseColor("#F2F2F2")
            else -> Color.parseColor("#E6DEC8")
        }
        val badgeTextColor = when {
            isLightReadable -> Color.parseColor("#2F7D4C")
            isWarriorRed -> Color.parseColor("#FF8A65")
            else -> Color.parseColor("#8EE3AA")
        }
        val refreshTint = when {
            isLightReadable -> Color.parseColor("#355943")
            isWarriorRed -> Color.parseColor("#F5ECEA")
            else -> Color.parseColor("#E8E4DA")
        }

        val primaryQuoteText = "\u201C${quote.text(effectiveQuoteLanguage)}\u201D"
        val sourceText = "\u2014 ${quote.source(effectiveQuoteLanguage)}"

        views.setTextViewText(R.id.widget_quote_text, primaryQuoteText)
        views.setTextColor(R.id.widget_quote_text, primaryTextColor)

        views.setTextViewText(R.id.widget_quote_source, sourceText)
        views.setTextColor(R.id.widget_quote_source, sourceTextColor)

        val shouldShowTranslation = !isCompact &&
            showTranslationSetting &&
            effectiveQuoteLanguage != appLanguage
        if (shouldShowTranslation) {
            views.setViewVisibility(R.id.widget_quote_translation, View.VISIBLE)
            views.setTextViewText(R.id.widget_quote_translation, quote.text(appLanguage))
            views.setTextColor(R.id.widget_quote_translation, secondaryTextColor)
        } else {
            views.setViewVisibility(R.id.widget_quote_translation, View.GONE)
        }

        if (showGardenDays) {
            views.setViewVisibility(R.id.widget_garden_days, View.VISIBLE)
            val badgeIcon = if (isWarriorRed) "\u2694\uFE0F" else "\uD83C\uDF31"
            val badgeText = "$badgeIcon ${locContext.getString(R.string.widget_garden_days_badge, gardenDays.toInt())}"
            views.setTextViewText(R.id.widget_garden_days, badgeText)
            views.setTextColor(R.id.widget_garden_days, badgeTextColor)
        } else {
            views.setViewVisibility(R.id.widget_garden_days, View.GONE)
        }

        views.setInt(R.id.widget_btn_refresh, "setColorFilter", refreshTint)

        // Tap quote body -> open ShiftHealth with full quote detail dialog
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

        // Tap refresh button -> shuffle immediately to another random quote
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
        style: WidgetBackgroundStyle,
        opacityPercent: Int,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        // Keep bitmap memory lightweight while preserving exact aspect ratio & crisp 20dp corner radius
        val scale = if (widthDp * density > 720f) 720f / (widthDp * density) else 1f
        val pxW = (widthDp * density * scale).toInt().coerceIn(160, 720)
        val pxH = (heightDp * density * scale).toInt().coerceIn(64, 480)
        val cornerPx = 20f * density * scale
        val strokePx = 1f * density * scale

        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        if (style == WidgetBackgroundStyle.TRANSPARENT) {
            return bitmap
        }

        val canvas = Canvas(bitmap)
        val rect = RectF(strokePx, strokePx, pxW - strokePx, pxH - strokePx)
        val clampedPercent = opacityPercent.coerceIn(0, 80)
        val fillAlpha = (clampedPercent * 255) / 100

        if (fillAlpha > 0) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.FILL
                color = when (style) {
                    WidgetBackgroundStyle.DARK_GLASS -> Color.argb(fillAlpha, 18, 26, 22)
                    WidgetBackgroundStyle.LIGHT_GARDEN -> Color.argb(fillAlpha, 244, 250, 245)
                    WidgetBackgroundStyle.WARRIOR_RED -> Color.argb(fillAlpha, 29, 12, 14)
                    WidgetBackgroundStyle.TRANSPARENT -> Color.TRANSPARENT
                }
            }
            canvas.drawRoundRect(rect, cornerPx, cornerPx, fillPaint)
        }

        // Subtle glass border
        val borderAlpha = ((clampedPercent * 1.1f).toInt().coerceIn(16, 88))
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokePx
            color = when (style) {
                WidgetBackgroundStyle.DARK_GLASS -> Color.argb(borderAlpha, 245, 242, 235)
                WidgetBackgroundStyle.LIGHT_GARDEN -> Color.argb(borderAlpha + 25, 67, 160, 98)
                WidgetBackgroundStyle.WARRIOR_RED -> Color.argb((borderAlpha + 35).coerceAtMost(140), 229, 57, 53)
                WidgetBackgroundStyle.TRANSPARENT -> Color.TRANSPARENT
            }
        }
        canvas.drawRoundRect(rect, cornerPx, cornerPx, borderPaint)

        return bitmap
    }
}
