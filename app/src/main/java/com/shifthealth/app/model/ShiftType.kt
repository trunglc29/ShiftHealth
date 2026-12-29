package com.shifthealth.app.model

import androidx.annotation.StringRes
import com.shifthealth.app.R

enum class ShiftType(
    val code: String,
    @StringRes val shortLabelRes: Int,
    @StringRes val fullLabelRes: Int,
    @StringRes val timeRangeRes: Int,
    @StringRes val bedtimeDescRes: Int
) {
    K1(
        code = "K1",
        shortLabelRes = R.string.shift_k1_short,
        fullLabelRes = R.string.shift_k1_full,
        timeRangeRes = R.string.shift_k1_range,
        bedtimeDescRes = R.string.shift_k1_bedtime_desc
    ),
    K2(
        code = "K2",
        shortLabelRes = R.string.shift_k2_short,
        fullLabelRes = R.string.shift_k2_full,
        timeRangeRes = R.string.shift_k2_range,
        bedtimeDescRes = R.string.shift_k2_bedtime_desc
    ),
    K3(
        code = "K3",
        shortLabelRes = R.string.shift_k3_short,
        fullLabelRes = R.string.shift_k3_full,
        timeRangeRes = R.string.shift_k3_range,
        bedtimeDescRes = R.string.shift_k3_bedtime_desc
    ),
    OFF(
        code = "OFF",
        shortLabelRes = R.string.shift_off_short,
        fullLabelRes = R.string.shift_off_full,
        timeRangeRes = R.string.shift_off_range,
        bedtimeDescRes = R.string.shift_off_bedtime_desc
    );

    companion object {
        val rotatingOrder: List<ShiftType> = listOf(K1, K2, K3)

        fun fromCode(code: String?): ShiftType {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: K1
        }
    }
}
