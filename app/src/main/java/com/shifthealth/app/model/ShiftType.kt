package com.shifthealth.app.model

enum class ShiftType(
    val code: String,
    val shortLabel: String,
    val fullLabel: String,
    val timeRange: String,
    val bedtimeDescription: String
) {
    K1(
        code = "K1",
        shortLabel = "k1",
        fullLabel = "Ca 1 (k1)",
        timeRange = "07:30 - 15:30",
        bedtimeDescription = "Chuẩn bị đi làm ca k1"
    ),
    K2(
        code = "K2",
        shortLabel = "k2",
        fullLabel = "Ca 2 (k2)",
        timeRange = "15:30 - 23:30",
        bedtimeDescription = "Nghỉ ngơi sau ca k2"
    ),
    K3(
        code = "K3",
        shortLabel = "k3",
        fullLabel = "Ca 3 (k3)",
        timeRange = "23:30 - 07:30",
        bedtimeDescription = "Ngủ bù sau ca đêm k3"
    ),
    OFF(
        code = "OFF",
        shortLabel = "Nghỉ",
        fullLabel = "Ngày nghỉ",
        timeRange = "Cả ngày",
        bedtimeDescription = "Đi ngủ ngày nghỉ"
    );

    companion object {
        val rotatingOrder: List<ShiftType> = listOf(K1, K2, K3)

        fun fromCode(code: String?): ShiftType {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: K1
        }
    }
}
