package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R
import com.shifthealth.app.model.ThemeStyle

enum class CompanionAllyId {
    STARTER,
    DAY_7,
    DAY_14_OR_K3,
    DAY_30,
    DAY_60,
    DAY_90
}

data class CompanionAlly(
    val id: CompanionAllyId,
    val requiredDays: Int,
    val alsoUnlocksOnGoodK3Sleep: Boolean = false,
    @StringRes val natureNameRes: Int,
    @StringRes val warriorNameRes: Int,
    @StringRes val cultivationNameRes: Int,
    @StringRes val natureNoteRes: Int,
    @StringRes val warriorNoteRes: Int,
    @StringRes val cultivationNoteRes: Int,
    @StringRes val unlockRuleRes: Int
) {
    @StringRes
    fun nameResFor(style: ThemeStyle): Int = when (style) {
        ThemeStyle.NATURE -> natureNameRes
        ThemeStyle.WARRIOR -> warriorNameRes
        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> cultivationNameRes
        ThemeStyle.FIRE -> natureNameRes
    }

    @StringRes
    fun noteResFor(style: ThemeStyle): Int = when (style) {
        ThemeStyle.NATURE -> natureNoteRes
        ThemeStyle.WARRIOR -> warriorNoteRes
        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> cultivationNoteRes
        ThemeStyle.FIRE -> natureNoteRes
    }

    fun isUnlocked(bestOrCurrentDays: Long, hasGoodK3Sleep: Boolean): Boolean {
        if (requiredDays <= 0) return true
        if (alsoUnlocksOnGoodK3Sleep && hasGoodK3Sleep) return true
        return bestOrCurrentDays >= requiredDays.toLong()
    }
}

object CompanionAllies {
    val all: List<CompanionAlly> = listOf(
        CompanionAlly(
            id = CompanionAllyId.STARTER,
            requiredDays = 0,
            natureNameRes = R.string.ally_0_nature_name,
            warriorNameRes = R.string.ally_0_warrior_name,
            cultivationNameRes = R.string.ally_0_cultivation_name,
            natureNoteRes = R.string.ally_0_nature_note,
            warriorNoteRes = R.string.ally_0_warrior_note,
            cultivationNoteRes = R.string.ally_0_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_starter
        ),
        CompanionAlly(
            id = CompanionAllyId.DAY_7,
            requiredDays = 7,
            natureNameRes = R.string.ally_1_nature_name,
            warriorNameRes = R.string.ally_1_warrior_name,
            cultivationNameRes = R.string.ally_1_cultivation_name,
            natureNoteRes = R.string.ally_1_nature_note,
            warriorNoteRes = R.string.ally_1_warrior_note,
            cultivationNoteRes = R.string.ally_1_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_7d
        ),
        CompanionAlly(
            id = CompanionAllyId.DAY_14_OR_K3,
            requiredDays = 14,
            alsoUnlocksOnGoodK3Sleep = true,
            natureNameRes = R.string.ally_2_nature_name,
            warriorNameRes = R.string.ally_2_warrior_name,
            cultivationNameRes = R.string.ally_2_cultivation_name,
            natureNoteRes = R.string.ally_2_nature_note,
            warriorNoteRes = R.string.ally_2_warrior_note,
            cultivationNoteRes = R.string.ally_2_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_14d_k3
        ),
        CompanionAlly(
            id = CompanionAllyId.DAY_30,
            requiredDays = 30,
            natureNameRes = R.string.ally_3_nature_name,
            warriorNameRes = R.string.ally_3_warrior_name,
            cultivationNameRes = R.string.ally_3_cultivation_name,
            natureNoteRes = R.string.ally_3_nature_note,
            warriorNoteRes = R.string.ally_3_warrior_note,
            cultivationNoteRes = R.string.ally_3_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_30d
        ),
        CompanionAlly(
            id = CompanionAllyId.DAY_60,
            requiredDays = 60,
            natureNameRes = R.string.ally_4_nature_name,
            warriorNameRes = R.string.ally_4_warrior_name,
            cultivationNameRes = R.string.ally_4_cultivation_name,
            natureNoteRes = R.string.ally_4_nature_note,
            warriorNoteRes = R.string.ally_4_warrior_note,
            cultivationNoteRes = R.string.ally_4_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_60d
        ),
        CompanionAlly(
            id = CompanionAllyId.DAY_90,
            requiredDays = 90,
            natureNameRes = R.string.ally_5_nature_name,
            warriorNameRes = R.string.ally_5_warrior_name,
            cultivationNameRes = R.string.ally_5_cultivation_name,
            natureNoteRes = R.string.ally_5_nature_note,
            warriorNoteRes = R.string.ally_5_warrior_note,
            cultivationNoteRes = R.string.ally_5_cultivation_note,
            unlockRuleRes = R.string.ally_unlock_90d
        )
    )

    fun activeLeadAlly(bestOrCurrentDays: Long, hasGoodK3Sleep: Boolean): CompanionAlly {
        return all.lastOrNull { it.isUnlocked(bestOrCurrentDays, hasGoodK3Sleep) } ?: all.first()
    }
}
