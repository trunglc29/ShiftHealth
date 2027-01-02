package com.shifthealth.app.model

enum class ShortcutCategory(val code: String) {
    ENGLISH("ENGLISH"),
    WORKOUT("WORKOUT");

    companion object {
        fun fromCode(code: String?): ShortcutCategory {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

enum class ShortcutType(val code: String) {
    APP("APP"),
    CHROME_URL("CHROME_URL"),
    LOCAL_PDF("LOCAL_PDF");

    companion object {
        fun fromCode(code: String?): ShortcutType {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CHROME_URL
        }
    }
}

data class ShortcutItem(
    val id: String,
    val category: ShortcutCategory,
    val title: String,
    val type: ShortcutType,
    val targetValue: String,
    val sortOrder: Int,
    val copiedInternalPath: String = ""
)

data class RoadmapState(
    val currentStage: Int = 1,
    val dayTypeOverride: String? = null, // "A", "B", or null (auto-alternate by date)
    val checkedMilestones: Set<String> = emptySet(),
    val updatedAt: Long = 0L,
    val isCollapsed: Boolean = false
)

data class DailyLogEntry(
    val dateIso: String,
    val englishDoneIds: Set<String> = emptySet(),
    val workoutDoneIds: Set<String> = emptySet(),
    val sleepMinutes: Int = 0,
    val sleepStatus: String = "NONE", // "ENOUGH", "SHORT", "NONE"
    val updatedAt: Long = 0L
)

data class GistSyncConfig(
    val token: String = "",
    val gistId: String = "",
    val lastSyncMillis: Long = 0L,
    val autoSyncEnabled: Boolean = true
) {
    val isConfigured: Boolean
        get() = token.isNotBlank()
}
