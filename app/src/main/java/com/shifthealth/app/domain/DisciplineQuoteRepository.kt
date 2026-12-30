package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.util.AppLanguage
import java.time.LocalDate
import java.util.Locale

enum class QuoteSource(@StringRes val labelRes: Int) {
    THO_KHANG(R.string.quote_source_tho_khang),
    DUC_HAI(R.string.quote_source_duc_hai),
    PHAP_CU(R.string.quote_source_phap_cu),
    DAO_DUC_KINH(R.string.quote_source_dao_duc),
    NAM_HOA_KINH(R.string.quote_source_nam_hoa),
    TINH_MENH(R.string.quote_source_tinh_menh),
    LIEU_PHAM(R.string.quote_source_lieu_pham),
    BAT_NHA(R.string.quote_source_bat_nha),
    CAM_UNG(R.string.quote_source_cam_ung),
    NOI_KINH(R.string.quote_source_noi_kinh)
}

data class DisciplineQuote(
    val id: String,
    val category: QuoteSource,
    val textVi: String,
    val sourceVi: String,
    val textEn: String,
    val sourceEn: String,
    val textZh: String,
    val sourceZh: String
) {
    fun text(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> textVi
        AppLanguage.EN -> textEn
        AppLanguage.ZH -> textZh
    }

    fun source(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> sourceVi
        AppLanguage.EN -> sourceEn
        AppLanguage.ZH -> sourceZh
    }

    fun matchesQuery(rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return true
        return textVi.lowercase(Locale.ROOT).contains(q) ||
            sourceVi.lowercase(Locale.ROOT).contains(q) ||
            textEn.lowercase(Locale.ROOT).contains(q) ||
            sourceEn.lowercase(Locale.ROOT).contains(q) ||
            textZh.lowercase(Locale.ROOT).contains(q) ||
            sourceZh.lowercase(Locale.ROOT).contains(q)
    }
}

object DisciplineQuoteRepository {

    val quotes: List<DisciplineQuote> by lazy {
        DisciplineQuotesPart1.items + DisciplineQuotesPart2.items
    }

    fun resolveEffectiveLanguage(
        mode: QuoteLanguageMode,
        appLanguage: AppLanguage
    ): AppLanguage = when (mode) {
        QuoteLanguageMode.FOLLOW_APP -> appLanguage
        QuoteLanguageMode.VI -> AppLanguage.VI
        QuoteLanguageMode.EN -> AppLanguage.EN
        QuoteLanguageMode.ZH -> AppLanguage.ZH
    }

    fun findById(id: String?): DisciplineQuote? {
        if (id.isNullOrBlank()) return null
        return quotes.firstOrNull { it.id == id }
    }

    fun quoteOfTheDay(date: LocalDate = LocalDate.now()): DisciplineQuote {
        val list = quotes
        val index = Math.floorMod(date.toEpochDay(), list.size.toLong()).toInt()
        return list[index]
    }

    fun randomQuote(excludingId: String? = null): DisciplineQuote {
        val list = quotes
        val pool = if (excludingId != null && list.size > 1) {
            list.filter { it.id != excludingId }
        } else {
            list
        }
        return pool.random()
    }

    fun shortQuoteForCompactWidget(
        language: AppLanguage,
        maxChars: Int = 95,
        excludingId: String? = null
    ): DisciplineQuote {
        val shortPool = quotes.filter { quote ->
            val len = quote.text(language).length
            val okLen = if (language == AppLanguage.ZH) len <= 46 else len <= maxChars
            okLen && quote.id != excludingId
        }
        if (shortPool.isNotEmpty()) return shortPool.random()
        val anyShort = quotes.filter { quote ->
            val len = quote.text(language).length
            if (language == AppLanguage.ZH) len <= 60 else len <= maxChars + 25
        }
        return anyShort.minByOrNull { it.text(language).length } ?: quoteOfTheDay()
    }

    fun filterQuotes(
        source: QuoteSource?,
        favoritesOnly: Boolean,
        favoriteIds: Set<String>,
        query: String
    ): List<DisciplineQuote> {
        return quotes.filter { quote ->
            val sourceMatch = source == null || quote.category == source
            val favMatch = !favoritesOnly || quote.id in favoriteIds
            val queryMatch = quote.matchesQuery(query)
            sourceMatch && favMatch && queryMatch
        }
    }
}
