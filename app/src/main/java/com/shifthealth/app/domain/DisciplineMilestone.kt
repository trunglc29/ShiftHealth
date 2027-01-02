package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R
import com.shifthealth.app.model.ThemeStyle

enum class MilestoneStatus {
    ACHIEVED_CURRENT,
    ACHIEVED_HISTORICAL,
    LOCKED
}

data class DisciplineMilestone(
    val days: Int,
    @StringRes val natureTitleRes: Int,
    @StringRes val warriorTitleRes: Int,
    @StringRes val cultivationTitleRes: Int,
    @StringRes val fireTitleRes: Int,
    val isGold: Boolean = false
) {
    @StringRes
    fun titleResFor(themeStyle: ThemeStyle): Int = when (themeStyle) {
        ThemeStyle.NATURE -> natureTitleRes
        ThemeStyle.WARRIOR -> warriorTitleRes
        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> cultivationTitleRes
        ThemeStyle.FIRE -> fireTitleRes
    }

    @StringRes
    fun titleResFor(isWarrior: Boolean): Int = if (isWarrior) warriorTitleRes else natureTitleRes
}

data class NextMilestoneTarget(
    val targetDays: Int,
    @StringRes val baseTitleRes: Int,
    val infiniteTierNumber: Int? = null,
    val progress: Float
)

object DisciplineMilestones {

    const val INFINITE_BASE_DAYS = 365L
    const val INFINITE_TIER_STEP_DAYS = 180L
    private const val DAY_MILLIS = 86_400_000.0

    val all: List<DisciplineMilestone> = listOf(
        DisciplineMilestone(
            days = 1,
            natureTitleRes = R.string.plant_stage_0_title,
            warriorTitleRes = R.string.warrior_stage_0_title,
            cultivationTitleRes = R.string.rtoc_martial_0_name,
            fireTitleRes = R.string.fire_stage_0_title
        ),
        DisciplineMilestone(
            days = 3,
            natureTitleRes = R.string.plant_stage_1_title,
            warriorTitleRes = R.string.warrior_stage_1_title,
            cultivationTitleRes = R.string.rtoc_martial_1_name,
            fireTitleRes = R.string.fire_stage_1_title
        ),
        DisciplineMilestone(
            days = 7,
            natureTitleRes = R.string.plant_stage_2_title,
            warriorTitleRes = R.string.warrior_stage_2_title,
            cultivationTitleRes = R.string.rtoc_martial_2_name,
            fireTitleRes = R.string.fire_stage_2_title
        ),
        DisciplineMilestone(
            days = 14,
            natureTitleRes = R.string.plant_stage_3_title,
            warriorTitleRes = R.string.warrior_stage_3_title,
            cultivationTitleRes = R.string.rtoc_martial_3_name,
            fireTitleRes = R.string.fire_stage_3_title
        ),
        DisciplineMilestone(
            days = 30,
            natureTitleRes = R.string.plant_stage_4_title,
            warriorTitleRes = R.string.warrior_stage_4_title,
            cultivationTitleRes = R.string.rtoc_martial_4_name,
            fireTitleRes = R.string.fire_stage_4_title
        ),
        DisciplineMilestone(
            days = 60,
            natureTitleRes = R.string.plant_stage_5_title,
            warriorTitleRes = R.string.warrior_stage_5_title,
            cultivationTitleRes = R.string.rtoc_martial_5_name,
            fireTitleRes = R.string.fire_stage_5_title
        ),
        DisciplineMilestone(
            days = 90,
            natureTitleRes = R.string.plant_stage_6_title,
            warriorTitleRes = R.string.warrior_stage_6_title,
            cultivationTitleRes = R.string.rtoc_martial_6_name,
            fireTitleRes = R.string.fire_stage_6_title,
            isGold = true
        ),
        DisciplineMilestone(
            days = 180,
            natureTitleRes = R.string.plant_stage_7_title,
            warriorTitleRes = R.string.warrior_stage_7_title,
            cultivationTitleRes = R.string.rtoc_martial_7_name,
            fireTitleRes = R.string.fire_stage_7_title,
            isGold = true
        ),
        DisciplineMilestone(
            days = 365,
            natureTitleRes = R.string.plant_stage_8_title,
            warriorTitleRes = R.string.warrior_stage_8_title,
            cultivationTitleRes = R.string.rtoc_martial_8_name,
            fireTitleRes = R.string.fire_stage_8_title,
            isGold = true
        )
    )

    fun evaluateStatus(
        milestone: DisciplineMilestone,
        currentCompleteDays: Long,
        bestHistoricalCompleteDays: Long
    ): MilestoneStatus {
        return when {
            currentCompleteDays >= milestone.days -> MilestoneStatus.ACHIEVED_CURRENT
            bestHistoricalCompleteDays >= milestone.days -> MilestoneStatus.ACHIEVED_HISTORICAL
            else -> MilestoneStatus.LOCKED
        }
    }

    fun infiniteExtraStars(completeDays: Long): Int {
        if (completeDays < INFINITE_BASE_DAYS) return 0
        return ((completeDays - INFINITE_BASE_DAYS) / INFINITE_TIER_STEP_DAYS).toInt()
    }

    fun infiniteTierNumber(completeDays: Long): Int {
        if (completeDays < INFINITE_BASE_DAYS) return 1
        return infiniteExtraStars(completeDays) + 1
    }

    fun nextTarget(elapsedMillis: Long, themeStyle: ThemeStyle): NextMilestoneTarget {
        val safeElapsed = elapsedMillis.coerceAtLeast(0L)
        val completeDays = safeElapsed / 86_400_000L
        val nextFixed = all.firstOrNull { completeDays < it.days }
        if (nextFixed != null) {
            val progress = (safeElapsed.toDouble() / (nextFixed.days * DAY_MILLIS))
                .toFloat()
                .coerceIn(0f, 1f)
            return NextMilestoneTarget(
                targetDays = nextFixed.days,
                baseTitleRes = nextFixed.titleResFor(themeStyle),
                infiniteTierNumber = null,
                progress = progress
            )
        }

        // Uncapped infinite progression: every +180 days beyond 365 advances Realm / Tier
        val extraTiers = infiniteExtraStars(completeDays)
        val prevTierStartDays = INFINITE_BASE_DAYS + extraTiers * INFINITE_TIER_STEP_DAYS
        val nextTierTargetDays = (prevTierStartDays + INFINITE_TIER_STEP_DAYS).toInt()
        val nextTierNum = extraTiers + 2
        val progress = ((safeElapsed.toDouble() - prevTierStartDays * DAY_MILLIS) /
            (INFINITE_TIER_STEP_DAYS * DAY_MILLIS))
            .toFloat()
            .coerceIn(0f, 1f)
        val apexTitleRes = when (themeStyle) {
            ThemeStyle.NATURE -> R.string.plant_stage_8_title
            ThemeStyle.WARRIOR -> R.string.warrior_stage_8_title
            ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> R.string.rtoc_martial_8_name
            ThemeStyle.FIRE -> R.string.fire_stage_8_title
        }
        return NextMilestoneTarget(
            targetDays = nextTierTargetDays,
            baseTitleRes = apexTitleRes,
            infiniteTierNumber = nextTierNum,
            progress = progress
        )
    }
}
