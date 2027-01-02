package com.shifthealth.app.domain

import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ShortcutType
import java.time.LocalDate

data class IeltsMilestoneDef(
    val id: String,
    val stage: Int,
    val label: String
)

data class IeltsStageDef(
    val stage: Int,
    val name: String,
    val levelRange: String,
    val weeksRange: String,
    val focusSummary: String,
    val milestones: List<IeltsMilestoneDef>
)

data class DailyChecklistTask(
    val id: String,
    val category: ShortcutCategory,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val primaryShortcutId: String,
    val secondaryShortcutId: String? = null
)

data class EnglishDailyPlan(
    val effectiveDayType: String, // "A" or "B"
    val windowHint: String,
    val totalDurationLabel: String,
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
            name = "Chặng 1 — Dựng nền",
            levelRange = "A2 → B1+",
            weeksRange = "Tuần 1–8",
            focusSummary = "Anki (4000 Words Book 1 + 01. Error Log), PDF English Grammar in Use (4 nhóm: Thì, Mạo từ, Mệnh đề quan hệ, Bị động/Modals), DOL English (chép chính tả + Shadowing bài vừa chép), Gemini (sửa đoạn viết 60–80 từ & nói tự do 1 phút).",
            milestones = listOf(
                IeltsMilestoneDef("s1-book1", 1, "Xong 4000 Words Book 1 trên Anki"),
                IeltsMilestoneDef("s1-egu", 1, "Xong 4 nhóm cốt lõi English Grammar in Use"),
                IeltsMilestoneDef("s1-dictation", 1, "Chép chính tả B1 đạt ≥ 85%"),
                IeltsMilestoneDef("s1-entry50", 1, "Test đầu vào đạt ~5.0")
            )
        ),
        IeltsStageDef(
            stage = 2,
            name = "Chặng 2 — Vào khuôn IELTS",
            levelRange = "5.0 → 6.0",
            weeksRange = "Tuần 9–16",
            focusSummary = "Anki (Book 2–3 + Collocations 10 chủ đề + 01. Error Log), Ngữ pháp nâng cao (câu phức, điều kiện, rút gọn mệnh đề, so sánh số liệu Task 1), DOL / Study4 (từng Passage Reading & Section Listening), Gemini (Task 1/2 tách khung + Speaking Part 1–2).",
            milestones = listOf(
                IeltsMilestoneDef("s2-lr65", 2, "Đọc / Nghe tách phần trung bình ≥ 65%"),
                IeltsMilestoneDef("s2-writing10", 2, "Viết trọn vẹn ≥ 10 Task 1 & ≥ 10 Task 2 đúng bố cục"),
                IeltsMilestoneDef("s2-speak2m", 2, "Nói Part 2 liên tục 2 phút không đứng hình")
            )
        ),
        IeltsStageDef(
            stage = 3,
            name = "Chặng 3 — Luyện đề & Siết lỗi",
            levelRange = "6.0 → Pure 6.5+",
            weeksRange = "Tuần 17–28",
            focusSummary = "Anki (ôn duy trì 0 từ mới sách, chỉ nạp paraphrase & lỗi lặp từ đề), Study4 / DOL (12–15 Full Test Cambridge 10–19 bấm giờ thật + chữa sâu 100% câu sai), Gemini (chấm Full Writing 20p/40p theo 4 tiêu chí + phỏng vấn Speaking Part 1–2–3 trên Gemini Live).",
            milestones = listOf(
                IeltsMilestoneDef("s3-cam3", 3, "3 đề Cambridge liên tiếp đạt Reading & Listening ≥ 6.5–7.0"),
                IeltsMilestoneDef("s3-ws60", 3, "Writing & Speaking chấm chặt ổn định 6.0–6.5")
            )
        )
    )

    fun defaultShortcuts(): List<ShortcutItem> = listOf(
        // Area 1: ENGLISH (no DailyDictation)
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
            title = "DOL English Tự học",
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
            title = "Gemini / Live",
            type = ShortcutType.APP,
            targetValue = "com.google.android.apps.bard",
            sortOrder = 3
        ),
        ShortcutItem(
            id = SHORTCUT_EGU_PDF,
            category = ShortcutCategory.ENGLISH,
            title = "PDF English Grammar in Use",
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
            title = "PDF Giáo án dây kháng lực",
            type = ShortcutType.LOCAL_PDF,
            targetValue = "",
            sortOrder = 0
        )
    )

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
                windowHint = "Ca K3 (23:30–07:30) • Chế độ Bảo vệ giấc ngủ (khóa nhắc học nặng)",
                totalDurationLabel = "30 phút nhẹ",
                isSleepProtectionMode = true,
                tasks = listOf(
                    DailyChecklistTask(
                        id = "eng-anki",
                        category = ShortcutCategory.ENGLISH,
                        title = "Anki duy trì (Today only = 0 từ mới)",
                        subtitle = "Chỉ dọn thẻ đến hạn + 01. Error Log — không nạp từ mới để bảo vệ não ca đêm",
                        durationLabel = "20 phút",
                        primaryShortcutId = SHORTCUT_ANKI
                    ),
                    DailyChecklistTask(
                        id = "eng-listen",
                        category = ShortcutCategory.ENGLISH,
                        title = "Nghe thả lỏng nhẹ nhàng",
                        subtitle = "Nghe lại bài cũ hoặc audio ngắn thư giãn trên DOL trước/sau nghỉ",
                        durationLabel = "10 phút",
                        primaryShortcutId = SHORTCUT_DOL
                    )
                )
            )

            ShiftType.OFF -> {
                val morningSub = when (safeStage) {
                    1 -> "Anki 30p + Học sâu 2 Unit EGU & chép chính tả/viết đoạn hoàn chỉnh"
                    2 -> "Anki 30p + Làm 1 Passage Reading + 2 Section Listening bấm giờ & viết 1 bài Task 1/2"
                    else -> "Anki 30p (0 từ mới sách) + Làm Full Test Reading/Listening Cambridge bấm giờ thật"
                }
                EnglishDailyPlan(
                    effectiveDayType = dayType,
                    windowHint = "Ngày nghỉ (OFF) • 2 phiên Sáng & Tối tránh quá tải",
                    totalDurationLabel = "3,5 – 4 giờ",
                    isSleepProtectionMode = false,
                    tasks = listOf(
                        DailyChecklistTask(
                            id = "eng-off-morning",
                            category = ShortcutCategory.ENGLISH,
                            title = "Phiên Sáng — Anki + Luyện chuyên sâu",
                            subtitle = morningSub,
                            durationLabel = "2 giờ",
                            primaryShortcutId = if (safeStage == 1) SHORTCUT_EGU_PDF else SHORTCUT_STUDY4,
                            secondaryShortcutId = SHORTCUT_ANKI
                        ),
                        DailyChecklistTask(
                            id = "eng-off-evening",
                            category = ShortcutCategory.ENGLISH,
                            title = "Phiên Tối — Chữa 100% lỗi sai + Speaking Live",
                            subtitle = "Chữa sâu mọi câu sai nạp vào 01. Error Log + Phỏng vấn Speaking 20–30p trên Gemini Live",
                            durationLabel = "1,5 – 2 giờ",
                            primaryShortcutId = SHORTCUT_GEMINI,
                            secondaryShortcutId = SHORTCUT_ANKI
                        )
                    )
                )
            }

            ShiftType.K1, ShiftType.K2 -> {
                val windowHint = if (todayShift == ShiftType.K1) {
                    "Ca K1 (07:30–15:30) • Khung gợi ý: 16:30 – 21:00 (2 phiên)"
                } else if (yesterdayShift == ShiftType.K3) {
                    "Ca K2 sau K3 • Tự dời khung học sang 11:00 – 14:00 (sau khi ngủ bù)"
                } else {
                    "Ca K2 (15:30–23:30) • Khung gợi ý: 08:30 – 14:00 (2 phiên)"
                }

                val ankiSub = when (safeStage) {
                    1 -> "Dọn 01. Error Log + thẻ ôn + 25–30 từ mới Book 1"
                    2 -> "Dọn 01. Error Log + thẻ ôn + 25–30 từ mới Book 2–3 / Collocations"
                    else -> "Ôn duy trì 0 từ mới sách — chỉ nạp paraphrase & lỗi lặp từ đề Cambridge"
                }

                val listenTitle: String
                val listenSub: String
                val listenShortcut: String
                when (safeStage) {
                    1 -> {
                        listenTitle = "Phiên 2a — Chép chính tả + Shadowing 10p"
                        listenSub = "Chép chính tả B1 trên DOL English rồi Shadowing ngay chính bài vừa chép"
                        listenShortcut = SHORTCUT_DOL
                    }
                    2 -> {
                        listenTitle = "Phiên 2a — 1–2 Section Listening + Chữa lỗi"
                        listenSub = "Làm Section Listening trên DOL / Study4 và chép kỹ chỗ nghe sót"
                        listenShortcut = SHORTCUT_DOL
                    }
                    else -> {
                        listenTitle = "Phiên 2a — Listening Full Test + Bẫy Paraphrase"
                        listenSub = "Làm đề Listening Cambridge bấm giờ trên Study4 / DOL + soi bẫy paraphrase"
                        listenShortcut = SHORTCUT_STUDY4
                    }
                }

                val blockTask = if (dayType == "A") {
                    val subA = when (safeStage) {
                        1 -> "Học 1 Unit PDF EGU (4 nhóm cốt lõi) → Viết đoạn 60–80 từ gửi Gemini sửa → nạp lỗi vào Anki"
                        2 -> "Ngữ pháp nâng cao (câu phức/so sánh số liệu) → Viết Task 1/2 tách khung gửi Gemini chấm"
                        else -> "Viết Full Task 1 (20p) hoặc Task 2 (40p) → Gemini chấm 4 tiêu chí → nạp lỗi vào 01. Error Log"
                    }
                    DailyChecklistTask(
                        id = "eng-block",
                        category = ShortcutCategory.ENGLISH,
                        title = "Phiên 2b (Ngày A) — Ngữ pháp + Viết với Gemini",
                        subtitle = subA,
                        durationLabel = "60 phút",
                        primaryShortcutId = SHORTCUT_EGU_PDF,
                        secondaryShortcutId = SHORTCUT_GEMINI
                    )
                } else {
                    val subB = when (safeStage) {
                        1 -> "Đọc 1 bài ngắn trên DOL rút từ hay → Nói tự do 1–15p cùng Gemini Live"
                        2 -> "Làm 1 Passage Reading trên DOL/Study4 → Luyện Speaking Part 1–2 cùng Gemini Live (15–20p)"
                        else -> "Làm Reading Cambridge bấm giờ trên Study4 → Phỏng vấn Speaking Part 1–2–3 qua Gemini Live"
                    }
                    DailyChecklistTask(
                        id = "eng-block",
                        category = ShortcutCategory.ENGLISH,
                        title = "Phiên 2b (Ngày B) — Đọc + Nói trên Gemini Live",
                        subtitle = subB,
                        durationLabel = "60 phút",
                        primaryShortcutId = if (safeStage == 3) SHORTCUT_STUDY4 else SHORTCUT_DOL,
                        secondaryShortcutId = SHORTCUT_GEMINI
                    )
                }

                EnglishDailyPlan(
                    effectiveDayType = dayType,
                    windowHint = windowHint,
                    totalDurationLabel = "2 giờ (2 phiên)",
                    isSleepProtectionMode = false,
                    tasks = listOf(
                        DailyChecklistTask(
                            id = "eng-anki",
                            category = ShortcutCategory.ENGLISH,
                            title = "Phiên 1 — Anki (Từ vựng & Error Log)",
                            subtitle = ankiSub,
                            durationLabel = "30 phút",
                            primaryShortcutId = SHORTCUT_ANKI
                        ),
                        DailyChecklistTask(
                            id = "eng-listen",
                            category = ShortcutCategory.ENGLISH,
                            title = listenTitle,
                            subtitle = listenSub,
                            durationLabel = "30 phút",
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
                    title = "Giãn cơ cổ vai gáy & mở ngực (Ca K3)",
                    subtitle = "Xoay khớp nhẹ 5 phút + kéo dây kháng lực mở lưng trên giải tỏa mỏi ca đêm",
                    durationLabel = "10 phút",
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-2",
                    category = ShortcutCategory.WORKOUT,
                    title = "Thở sâu & thả lỏng thắt lưng",
                    subtitle = "Tư thế Mèo–Bò + giãn gân kheo nhẹ giúp dễ vào giấc ngủ bù ban ngày",
                    durationLabel = "5 phút",
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                )
            )
        } else {
            listOf(
                DailyChecklistTask(
                    id = "wo-band-1",
                    category = ShortcutCategory.WORKOUT,
                    title = "Khởi động khớp & Dây kháng lực thân trên",
                    subtitle = "3 hiệp Band Pull-Apart + Band Row / Chest Press theo giáo án PDF",
                    durationLabel = "10 phút",
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-2",
                    category = ShortcutCategory.WORKOUT,
                    title = "Dây kháng lực thân dưới & Core",
                    subtitle = "3 hiệp Band Squat / Glute Bridge + Plank giữ 45–60 giây",
                    durationLabel = "10 phút",
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                ),
                DailyChecklistTask(
                    id = "wo-band-3",
                    category = ShortcutCategory.WORKOUT,
                    title = "Giãn cơ hồi phục sau buổi tập",
                    subtitle = "Giãn vai, lưng dưới và gân kheo — tích dấu hoàn thành buổi tập hôm nay",
                    durationLabel = "5 phút",
                    primaryShortcutId = SHORTCUT_WORKOUT_BAND_PDF
                )
            )
        }
    }
}
