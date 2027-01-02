package com.shifthealth.app.domain

import android.content.Context
import androidx.annotation.StringRes
import com.shifthealth.app.R
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ShortcutType
import java.time.LocalDate

data class IeltsMilestoneDef(
    val id: String,
    val stage: Int,
    @StringRes val labelRes: Int
)

data class IeltsStageDef(
    val stage: Int,
    @StringRes val nameRes: Int,
    val levelRange: String,
    @StringRes val weeksRangeRes: Int,
    @StringRes val focusSummaryRes: Int,
    val milestones: List<IeltsMilestoneDef>
)

data class DailyChecklistTask(
    val id: String,
    val category: ShortcutCategory,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val durationLabelRes: Int,
    val primaryShortcutId: String,
    val secondaryShortcutId: String? = null
)

data class EnglishDailyPlan(
    val effectiveDayType: String, // "A" or "B"
    @StringRes val windowHintRes: Int,
    @StringRes val totalDurationLabelRes: Int,
    val isSleepProtectionMode: Boolean,
    val tasks: List<DailyChecklistTask>
)

object IeltsRoadmapEngine {

    const val SHORTCUT_ANKI = "eng-anki"
    const val SHORTCUT_DOL = "eng-dol"
    const val SHORTCUT_STUDY4 = "eng-study4"
    const val SHORTCUT_GEMINI = "eng-gemini"
    const val SHORTCUT_EGU_PDF = "eng-egu-pdf"
    const val SHORTCUT_NOTEBOOKLM = "eng-notebooklm"
    const val SHORTCUT_WORKOUT_BAND_PDF = "wo-band-pdf"

    val stages: List<IeltsStageDef> = listOf(
        IeltsStageDef(
            stage = 1,
            nameRes = R.string.ielts_s1_name,
            levelRange = "A2 → B1+",
            weeksRangeRes = R.string.ielts_s1_weeks,
            focusSummaryRes = R.string.ielts_s1_focus,
            milestones = listOf(
                IeltsMilestoneDef("s1-book1", 1, R.string.ielts_s1_m1),
                IeltsMilestoneDef("s1-egu", 1, R.string.ielts_s1_m2),
                IeltsMilestoneDef("s1-dictation", 1, R.string.ielts_s1_m3),
                IeltsMilestoneDef("s1-entry50", 1, R.string.ielts_s1_m4)
            )
        ),
        IeltsStageDef(
            stage = 2,
            nameRes = R.string.ielts_s2_name,
            levelRange = "5.0 → 6.0",
            weeksRangeRes = R.string.ielts_s2_weeks,
            focusSummaryRes = R.string.ielts_s2_focus,
            milestones = listOf(
                IeltsMilestoneDef("s2-lr65", 2, R.string.ielts_s2_m1),
                IeltsMilestoneDef("s2-writing10", 2, R.string.ielts_s2_m2),
                IeltsMilestoneDef("s2-speak2m", 2, R.string.ielts_s2_m3)
            )
        ),
        IeltsStageDef(
            stage = 3,
            nameRes = R.string.ielts_s3_name,
            levelRange = "6.0 → Pure 6.5+",
            weeksRangeRes = R.string.ielts_s3_weeks,
            focusSummaryRes = R.string.ielts_s3_focus,
            milestones = listOf(
                IeltsMilestoneDef("s3-cam3", 3, R.string.ielts_s3_m1),
                IeltsMilestoneDef("s3-ws60", 3, R.string.ielts_s3_m2)
            )
        )
    )

    fun defaultShortcuts(): List<ShortcutItem> = listOf(
        // Area 1: ENGLISH
        ShortcutItem(
            id = SHORTCUT_ANKI,
            category = ShortcutCategory.ENGLISH,
            title = "AnkiDroid",
            type = ShortcutType.APP,
            targetValue = "com.ichi2.anki",
            sortOrder = 0
        ),
        ShortcutItem(
            id = SHORTCUT_DOL,
            category = ShortcutCategory.ENGLISH,
            title = "DOL English",
            type = ShortcutType.CHROME_URL,
            targetValue = "https://tuhocielts.dolenglish.vn",
            sortOrder = 1
        ),
        ShortcutItem(
            id = SHORTCUT_STUDY4,
            category = ShortcutCategory.ENGLISH,
            title = "Study4 IELTS",
            type = ShortcutType.CHROME_URL,
            targetValue = "https://study4.com",
            sortOrder = 2
        ),
        ShortcutItem(
            id = SHORTCUT_GEMINI,
            category = ShortcutCategory.ENGLISH,
            title = "Gemini AI",
            type = ShortcutType.APP,
            targetValue = "com.google.android.apps.bard",
            sortOrder = 3
        ),
        ShortcutItem(
            id = SHORTCUT_EGU_PDF,
            category = ShortcutCategory.ENGLISH,
            title = "", // Resolved dynamically via localized string unless user enters custom title
            type = ShortcutType.LOCAL_PDF,
            targetValue = "",
            sortOrder = 4
        ),
        ShortcutItem(
            id = SHORTCUT_NOTEBOOKLM,
            category = ShortcutCategory.ENGLISH,
            title = "NotebookLM",
            type = ShortcutType.CHROME_URL,
            targetValue = "https://notebooklm.google.com",
            sortOrder = 5
        ),
        // Area 2: WORKOUT (strictly separate)
        ShortcutItem(
            id = SHORTCUT_WORKOUT_BAND_PDF,
            category = ShortcutCategory.WORKOUT,
            title = "", // Resolved dynamically via localized string unless user enters custom title
            type = ShortcutType.LOCAL_PDF,
            targetValue = "",
            sortOrder = 0
        )
    )

    private val legacyEguTitles = setOf("", "PDF English Grammar in Use", "PDF Ngữ pháp", "Grammar PDF", "语法 PDF")
    private val legacyWorkoutPdfTitles = setOf("", "PDF Giáo án dây kháng lực", "PDF Dây kháng lực", "Band Guide PDF", "弹力带 PDF")

    /**
     * Resolves a clean, locale-aware display title for built-in shortcuts while preserving
     * any custom title the user has explicitly entered.
     */
    fun resolveDisplayTitle(context: Context, item: ShortcutItem): String {
        val raw = item.title.trim()
        return when (item.id) {
            SHORTCUT_DOL -> if (raw.isBlank() || raw == "DOL English Tự học") "DOL English" else raw
            SHORTCUT_GEMINI -> if (raw.isBlank() || raw == "Gemini / Live") "Gemini AI" else raw
            SHORTCUT_EGU_PDF -> if (raw in legacyEguTitles) context.getString(R.string.shortcut_default_egu_pdf) else raw
            SHORTCUT_WORKOUT_BAND_PDF -> if (raw in legacyWorkoutPdfTitles) context.getString(R.string.shortcut_default_workout_pdf) else raw
            else -> raw.ifBlank {
                when (item.type) {
                    ShortcutType.LOCAL_PDF -> context.getString(R.string.shortcut_fallback_pdf_name)
                    ShortcutType.CHROME_URL -> context.getString(R.string.shortcut_fallback_url_name)
                    ShortcutType.APP -> context.getString(R.string.shortcut_fallback_app_name)
                }
            }
        }
    }

    fun resolveDayType(date: LocalDate, override: String?): String {
        if (override == "A" || override == "B") return override
        return if (date.toEpochDay() % 2L == 0L) "A" else "B"
    }

    fun buildEnglishDailyPlan(
        date: LocalDate,
        todayShift: ShiftType,
        yesterdayShift: ShiftType,
        stage: Int,
        dayTypeOverride: String?
    ): EnglishDailyPlan {
        val safeStage = stage.coerceIn(1, 3)
        val dayType = resolveDayType(date, dayTypeOverride)

        return when (todayShift) {
            ShiftType.K3 -> EnglishDailyPlan(
                effectiveDayType = dayType,
                windowHintRes = R.string.plan_hint_k3,
                totalDurationLabelRes = R.string.plan_total_30m_light,
                isSleepProtectionMode = true,
                tasks = listOf(
                    DailyChecklistTask(
                        id = "eng-anki",
                        category = ShortcutCategory.ENGLISH,
                        titleRes = R.string.task_k3_anki_title,
                        subtitleRes = R.string.task_k3_anki_sub,
                        durationLabelRes = R.string.dur_20m,
                        primaryShortcutId = SHORTCUT_ANKI
                    ),
                    DailyChecklistTask(
                        id = "eng-listen",
                        category = ShortcutCategory.ENGLISH,
                        titleRes = R.string.task_k3_listen_title,
                        subtitleRes = R.string.task_k3_listen_sub,
                        durationLabelRes = R.string.dur_10m,
                        primaryShortcutId = SHORTCUT_DOL
                    )
                )
            )

            ShiftType.OFF -> {
                val morningSubRes = when (safeStage) {
                    1 -> R.string.task_off_morning_sub_s1
                    2 -> R.string.task_off_morning_sub_s2
                    else -> R.string.task_off_morning_sub_s3
                }
                EnglishDailyPlan(
                    effectiveDayType = dayType,
                    windowHintRes = R.string.plan_hint_off,
                    totalDurationLabelRes = R.string.plan_total_off,
                    isSleepProtectionMode = false,
                    tasks = listOf(
                        DailyChecklistTask(
                            id = "eng-off-morning",
                            category = ShortcutCategory.ENGLISH,
                            titleRes = R.string.task_off_morning_title,
                            subtitleRes = morningSubRes,
                            durationLabelRes = R.string.dur_2h,
                            primaryShortcutId = if (safeStage == 1) SHORTCUT_EGU_PDF else SHORTCUT_STUDY4,
                            secondaryShortcutId = SHORTCUT_ANKI
                        ),
                        DailyChecklistTask(
                            id = "eng-off-evening",
                            category = ShortcutCategory.ENGLISH,
                            titleRes = R.string.task_off_evening_title,
                            subtitleRes = R.string.task_off_evening_sub,
                            durationLabelRes = R.string.dur_1_5_2h,
                            primaryShortcutId = SHORTCUT_GEMINI,
                            secondaryShortcutId = SHORTCUT_ANKI
                        )
                    )
                )
            }

            ShiftType.K1, ShiftType.K2 -> {
                val windowHintRes = when {
                    todayShift == ShiftType.K1 -> R.string.plan_hint_k1
                    yesterdayShift == ShiftType.K3 -> R.string.plan_hint_k2_after_k3
                    else -> R.string.plan_hint_k2
                }

                val ankiSubRes = when (safeStage) {
                    1 -> R.string.task_k12_anki_sub_s1
                    2 -> R.string.task_k12_anki_sub_s2
                    else -> R.string.task_k12_anki_sub_s3
                }

                val listenTitleRes: Int
                val listenSubRes: Int
                val listenShortcut: String
                when (safeStage) {
                    1 -> {
                        listenTitleRes = R.string.task_k12_listen_title_s1
                        listenSubRes = R.string.task_k12_listen_sub_s1
                        listenShortcut = SHORTCUT_DOL
                    }
                    2 -> {
                        listenTitleRes = R.string.task_k12_listen_title_s2
                        listenSubRes = R.string.task_k12_listen_sub_s2
                        listenShortcut = SHORTCUT_DOL
                    }
                    else -> {
                        listenTitleRes = R.string.task_k12_listen_title_s3
                        listenSubRes = R.string.task_k12_listen_sub_s3
                        listenShortcut = SHORTCUT_STUDY4
                    }
                }

                val blockTask = if (dayType == "A") {
                    val subARes = when (safeStage) {
                        1 -> R.string.task_k12_block_a_sub_s1
                        2 -> R.string.task_k12_block_a_sub_s2
                        else -> R.string.task_k12_block_a_sub_s3
                    }
                    DailyChecklistTask(
                        id = "eng-block",
                        category = ShortcutCategory.ENGLISH,
                        titleRes = R.string.task_k12_block_a_title,
                        subtitleRes = subARes,
                        durationLabelRes = R.string.dur_60m,
                        primaryShortcutId = SHORTCUT_EGU_PDF,
                        secondaryShortcutId = SHORTCUT_GEMINI
                    )
                } else {
                    val subBRes = when (safeStage) {
                        1 -> R.string.task_k12_block_b_sub_s1
                        2 -> R.string.task_k12_block_b_sub_s2
                        else -> R.string.task_k12_block_b_sub_s3
                    }
                    DailyChecklistTask(
                        id = "eng-block",
                        category = ShortcutCategory.ENGLISH,
                        titleRes = R.string.task_k12_block_b_title,
                        subtitleRes = subBRes,
                        durationLabelRes = R.string.dur_60m,
                        primaryShortcutId = if (safeStage == 3) SHORTCUT_STUDY4 else SHORTCUT_DOL,
                        secondaryShortcutId = SHORTCUT_GEMINI
                    )
                }

                EnglishDailyPlan(
                    effectiveDayType = dayType,
                    windowHintRes = windowHintRes,
                    totalDurationLabelRes = R.string.plan_total_2h,
                    isSleepProtectionMode = false,
                    tasks = listOf(
                        DailyChecklistTask(
                            id = "eng-anki",
                            category = ShortcutCategory.ENGLISH,
                            titleRes = R.string.task_k12_anki_title,
                            subtitleRes = ankiSubRes,
                            durationLabelRes = R.string.dur_30m,
                            primaryShortcutId = SHORTCUT_ANKI
                        ),
                        DailyChecklistTask(
                            id = "eng-listen",
                            category = ShortcutCategory.ENGLISH,
                            titleRes = listenTitleRes,
                            subtitleRes = listenSubRes,
                            durationLabelRes = R.string.dur_30m,
                            primaryShortcutId = listenShortcut
                        ),
                        blockTask
                    )
                )
            }
        }
    }

    fun buildWorkoutDailyTasks(todayShift: ShiftType): List<DailyChecklistTask> {
        return if (todayShift == ShiftType.K3) {
            listOf(
                DailyChecklistTask(
                    id = "wo-band-1",
                    category = ShortcutCategory.WORKOUT,
                    titleRes = R.string.task_wo_k3_1_title,
                    subtitleRes = R.string.task_wo_k3_1_sub,
                    durationLabelRes = R.string.dur_10m,
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-2",
                    category = ShortcutCategory.WORKOUT,
                    titleRes = R.string.task_wo_k3_2_title,
                    subtitleRes = R.string.task_wo_k3_2_sub,
                    durationLabelRes = R.string.dur_5m,
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                )
            )
        } else {
            listOf(
                DailyChecklistTask(
                    id = "wo-band-1",
                    category = ShortcutCategory.WORKOUT,
                    titleRes = R.string.task_wo_reg_1_title,
                    subtitleRes = R.string.task_wo_reg_1_sub,
                    durationLabelRes = R.string.dur_10m,
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-2",
                    category = ShortcutCategory.WORKOUT,
                    titleRes = R.string.task_wo_reg_2_title,
                    subtitleRes = R.string.task_wo_reg_2_sub,
                    durationLabelRes = R.string.dur_10m,
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-3",
                    category = ShortcutCategory.WORKOUT,
                    titleRes = R.string.task_wo_reg_3_title,
                    subtitleRes = R.string.task_wo_reg_3_sub,
                    durationLabelRes = R.string.dur_5m,
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                )
            )
        }
    }
}
