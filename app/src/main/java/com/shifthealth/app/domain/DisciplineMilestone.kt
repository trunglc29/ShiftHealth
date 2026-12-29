package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R

enum class MilestoneStatus {
    ACHIEVED_CURRENT,
    ACHIEVED_HISTORICAL,
    LOCKED
}

data class DisciplineMilestone(
    val days: Int,
    @StringRes val titleRes: Int,
    val isGold: Boolean = false
)

object DisciplineMilestones {

    val all: List<DisciplineMilestone> = listOf(
        DisciplineMilestone(days = 1, titleRes = R.string.milestone_1),
        DisciplineMilestone(days = 3, titleRes = R.string.milestone_3),
        DisciplineMilestone(days = 7, titleRes = R.string.milestone_7),
        DisciplineMilestone(days = 14, titleRes = R.string.milestone_14),
        DisciplineMilestone(days = 21, titleRes = R.string.milestone_21),
        DisciplineMilestone(days = 30, titleRes = R.string.milestone_30),
        DisciplineMilestone(days = 60, titleRes = R.string.milestone_60),
        DisciplineMilestone(days = 90, titleRes = R.string.milestone_90, isGold = true),
        DisciplineMilestone(days = 180, titleRes = R.string.milestone_180),
        DisciplineMilestone(days = 365, titleRes = R.string.milestone_365, isGold = true),
        DisciplineMilestone(days = 500, titleRes = R.string.milestone_500, isGold = true),
        DisciplineMilestone(days = 1000, titleRes = R.string.milestone_1000, isGold = true)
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

    fun nextMilestone(currentCompleteDays: Long): DisciplineMilestone? {
        return all.firstOrNull { currentCompleteDays < it.days }
    }
}
