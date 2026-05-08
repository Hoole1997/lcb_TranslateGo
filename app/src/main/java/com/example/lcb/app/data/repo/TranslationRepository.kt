package com.example.lcb.app.data.repo

import com.example.lcb.app.data.db.HistoryDao
import com.example.lcb.app.data.db.HistoryEntity
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult
import com.example.lcb.app.domain.translator.TranslatorEngine
import kotlinx.coroutines.flow.Flow

/**
 * 翻译相关业务的统一入口。
 * ViewModel 只依赖这个类，不直接接触 [TranslatorEngine] 或 [HistoryDao]。
 */
class TranslationRepository(
    private val translator: TranslatorEngine,
    private val historyDao: HistoryDao,
) {

    /** 历史列表（倒序）。 */
    val histories: Flow<List<HistoryEntity>> = historyDao.observeAll()

    /** 收藏列表（倒序）。 */
    val favorites: Flow<List<HistoryEntity>> = historyDao.observeFavorites()

    /** 翻译并自动写一条历史记录。 */
    suspend fun translateAndSave(
        source: Language,
        target: Language,
        text: String,
    ): SavedTranslation {
        val result = translator.translate(source, target, text)
        val historyId = if (result.translatedText.isNotBlank() && result.sourceText.isNotBlank()) {
            historyDao.insert(
                HistoryEntity(
                    sourceLangCode = result.sourceLanguage.code,
                    targetLangCode = result.targetLanguage.code,
                    sourceText = result.sourceText,
                    translatedText = result.translatedText,
                    transliteration = result.transliteration,
                )
            )
        } else {
            null
        }
        return SavedTranslation(result = result, historyId = historyId)
    }

    /** 仅翻译，不写历史（例如反复实时翻译时只在用户结束输入后才写一次）。 */
    suspend fun translateOnly(
        source: Language,
        target: Language,
        text: String,
    ): TranslationResult = translator.translate(source, target, text)

    suspend fun toggleFavorite(id: Long, favorite: Boolean) {
        historyDao.setFavorite(id, favorite)
    }

    suspend fun deleteByIds(ids: List<Long>) {
        historyDao.deleteByIds(ids)
    }

    suspend fun clear() {
        historyDao.clear()
    }
}

data class SavedTranslation(
    val result: TranslationResult,
    val historyId: Long?,
)
