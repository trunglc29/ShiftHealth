package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R

data class MartialRealmInfo(
    val realmIndex: Int,
    val visualTier: Int,
    @StringRes val nameRes: Int,
    @StringRes val groupRes: Int,
    @StringRes val subNoteRes: Int,
    val minDays: Int,
    val nextTargetDays: Int?,
    val progress: Float,
    val infiniteTierNumber: Int = 1,
    val extraStarCount: Int = 0
)

data class ImmortalRealmInfo(
    val realmIndex: Int,
    val visualTier: Int,
    @StringRes val nameRes: Int,
    @StringRes val groupRes: Int,
    val qiStarLevel: Int?,
    val currentPoints: Int,
    val nextTargetPoints: Int,
    val progress: Float,
    val infiniteTierNumber: Int = 1,
    val extraStarCount: Int = 0
)

object CultivationRealms {

    private const val DAY_MILLIS = 86_400_000.0
    private const val INFINITE_IMMORTAL_BASE = 1750
    private const val INFINITE_IMMORTAL_STEP = 300

    private data class MartialDef(
        val minDays: Int,
        val visualTier: Int,
        @StringRes val nameRes: Int,
        @StringRes val groupRes: Int,
        @StringRes val subNoteRes: Int
    )

    private val martialDefs = listOf(
        MartialDef(0, 0, R.string.rtoc_martial_0_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_0_sub),
        MartialDef(2, 1, R.string.rtoc_martial_1_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_1_sub),
        MartialDef(4, 1, R.string.rtoc_martial_2_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_2_sub),
        MartialDef(7, 2, R.string.rtoc_martial_3_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_3_sub),
        MartialDef(14, 3, R.string.rtoc_martial_4_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_4_sub),
        MartialDef(21, 3, R.string.rtoc_martial_5_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_5_sub),
        MartialDef(30, 4, R.string.rtoc_martial_6_name, R.string.rtoc_group_mortal_martial, R.string.rtoc_martial_6_sub),
        MartialDef(45, 4, R.string.rtoc_martial_7_name, R.string.rtoc_group_manifest_three_heavens, R.string.rtoc_martial_7_sub),
        MartialDef(60, 5, R.string.rtoc_martial_8_name, R.string.rtoc_group_manifest_three_heavens, R.string.rtoc_martial_8_sub),
        MartialDef(90, 6, R.string.rtoc_martial_9_name, R.string.rtoc_group_manifest_three_heavens, R.string.rtoc_martial_9_sub),
        MartialDef(135, 6, R.string.rtoc_martial_10_name, R.string.rtoc_group_heart_three_steps, R.string.rtoc_martial_10_sub),
        MartialDef(180, 7, R.string.rtoc_martial_11_name, R.string.rtoc_group_heart_three_steps, R.string.rtoc_martial_11_sub),
        MartialDef(270, 7, R.string.rtoc_martial_12_name, R.string.rtoc_group_heart_three_steps, R.string.rtoc_martial_12_sub),
        MartialDef(365, 8, R.string.rtoc_martial_13_name, R.string.rtoc_group_martial_apex, R.string.rtoc_martial_13_sub)
    )

    private data class ImmortalDef(
        val minPoints: Int,
        val visualTier: Int,
        @StringRes val nameRes: Int,
        @StringRes val groupRes: Int
    )

    private val immortalDefs = listOf(
        ImmortalDef(0, 0, R.string.rtoc_immortal_0_name, R.string.rtoc_group_immortal_minor),
        ImmortalDef(28, 1, R.string.rtoc_immortal_1_name, R.string.rtoc_group_immortal_minor),
        ImmortalDef(50, 1, R.string.rtoc_immortal_2_name, R.string.rtoc_group_immortal_minor),
        ImmortalDef(80, 2, R.string.rtoc_immortal_3_name, R.string.rtoc_group_immortal_minor),
        ImmortalDef(120, 2, R.string.rtoc_immortal_4_name, R.string.rtoc_group_immortal_minor),
        ImmortalDef(170, 3, R.string.rtoc_immortal_5_name, R.string.rtoc_group_immortal_middle),
        ImmortalDef(230, 3, R.string.rtoc_immortal_6_name, R.string.rtoc_group_immortal_middle),
        ImmortalDef(300, 4, R.string.rtoc_immortal_7_name, R.string.rtoc_group_immortal_middle),
        ImmortalDef(380, 4, R.string.rtoc_immortal_8_name, R.string.rtoc_group_immortal_middle),
        ImmortalDef(470, 5, R.string.rtoc_immortal_9_name, R.string.rtoc_group_immortal_middle),
        ImmortalDef(580, 5, R.string.rtoc_immortal_10_name, R.string.rtoc_group_immortal_grand),
        ImmortalDef(700, 6, R.string.rtoc_immortal_11_name, R.string.rtoc_group_immortal_grand),
        ImmortalDef(840, 6, R.string.rtoc_immortal_12_name, R.string.rtoc_group_immortal_grand),
        ImmortalDef(1000, 7, R.string.rtoc_immortal_13_name, R.string.rtoc_group_immortal_grand),
        ImmortalDef(1200, 7, R.string.rtoc_immortal_14_name, R.string.rtoc_group_immortal_transcendent),
        ImmortalDef(1450, 8, R.string.rtoc_immortal_15_name, R.string.rtoc_group_immortal_transcendent),
        ImmortalDef(INFINITE_IMMORTAL_BASE, 8, R.string.rtoc_immortal_16_name, R.string.rtoc_group_immortal_transcendent)
    )

    fun martialRealmForElapsed(elapsedMillis: Long): MartialRealmInfo {
        val safeElapsed = elapsedMillis.coerceAtLeast(0L)
        val completeDays = safeElapsed / 86_400_000L
        val idx = martialDefs.indexOfLast { completeDays >= it.minDays }.coerceAtLeast(0)
        val def = martialDefs[idx]

        if (idx < martialDefs.lastIndex) {
            val nextDef = martialDefs[idx + 1]
            val span = (nextDef.minDays - def.minDays).coerceAtLeast(1) * DAY_MILLIS
            val progress = ((safeElapsed.toDouble() - def.minDays * DAY_MILLIS) / span)
                .toFloat()
                .coerceIn(0f, 1f)
            return MartialRealmInfo(
                realmIndex = idx,
                visualTier = def.visualTier,
                nameRes = def.nameRes,
                groupRes = def.groupRes,
                subNoteRes = def.subNoteRes,
                minDays = def.minDays,
                nextTargetDays = nextDef.minDays,
                progress = progress
            )
        }

        val extraStars = DisciplineMilestones.infiniteExtraStars(completeDays)
        val tier = DisciplineMilestones.infiniteTierNumber(completeDays)
        val prevStartDays = DisciplineMilestones.INFINITE_BASE_DAYS +
            extraStars * DisciplineMilestones.INFINITE_TIER_STEP_DAYS
        val nextDays = (prevStartDays + DisciplineMilestones.INFINITE_TIER_STEP_DAYS).toInt()
        val progress = ((safeElapsed.toDouble() - prevStartDays * DAY_MILLIS) /
            (DisciplineMilestones.INFINITE_TIER_STEP_DAYS * DAY_MILLIS))
            .toFloat()
            .coerceIn(0f, 1f)

        return MartialRealmInfo(
            realmIndex = idx,
            visualTier = 8,
            nameRes = def.nameRes,
            groupRes = def.groupRes,
            subNoteRes = def.subNoteRes,
            minDays = def.minDays,
            nextTargetDays = nextDays,
            progress = progress,
            infiniteTierNumber = tier,
            extraStarCount = extraStars
        )
    }

    fun martialRealmForDays(completeDays: Long): MartialRealmInfo {
        return martialRealmForElapsed(completeDays.coerceAtLeast(0L) * 86_400_000L)
    }

    fun computeHealthCultivationPoints(
        currentCompleteDays: Long,
        totalGoodSleeps: Int,
        totalWorkoutsDone: Int,
        bestHistoricalCompleteDays: Long
    ): Int {
        return (currentCompleteDays.coerceAtLeast(0L).toInt() +
            totalGoodSleeps.coerceAtLeast(0) * 3 +
            totalWorkoutsDone.coerceAtLeast(0) * 3 +
            (bestHistoricalCompleteDays.coerceAtLeast(0L) / 2L).toInt()).coerceAtLeast(0)
    }

    fun immortalRealmForPoints(points: Int): ImmortalRealmInfo {
        val safePts = points.coerceAtLeast(0)
        val idx = immortalDefs.indexOfLast { safePts >= it.minPoints }.coerceAtLeast(0)
        val def = immortalDefs[idx]

        if (idx < immortalDefs.lastIndex) {
            val nextDef = immortalDefs[idx + 1]
            val span = (nextDef.minPoints - def.minPoints).coerceAtLeast(1).toFloat()
            val progress = ((safePts - def.minPoints).toFloat() / span).coerceIn(0f, 1f)
            val qiStar = if (idx == 0) {
                ((safePts / 2) + 1).coerceIn(1, 14)
            } else {
                null
            }
            return ImmortalRealmInfo(
                realmIndex = idx,
                visualTier = def.visualTier,
                nameRes = def.nameRes,
                groupRes = def.groupRes,
                qiStarLevel = qiStar,
                currentPoints = safePts,
                nextTargetPoints = nextDef.minPoints,
                progress = progress
            )
        }

        val extraStars = ((safePts - INFINITE_IMMORTAL_BASE) / INFINITE_IMMORTAL_STEP).coerceAtLeast(0)
        val tier = extraStars + 1
        val prevStart = INFINITE_IMMORTAL_BASE + extraStars * INFINITE_IMMORTAL_STEP
        val nextTarget = prevStart + INFINITE_IMMORTAL_STEP
        val progress = ((safePts - prevStart).toFloat() / INFINITE_IMMORTAL_STEP.toFloat()).coerceIn(0f, 1f)

        return ImmortalRealmInfo(
            realmIndex = idx,
            visualTier = 8,
            nameRes = def.nameRes,
            groupRes = def.groupRes,
            qiStarLevel = null,
            currentPoints = safePts,
            nextTargetPoints = nextTarget,
            progress = progress,
            infiniteTierNumber = tier,
            extraStarCount = extraStars
        )
    }
}
