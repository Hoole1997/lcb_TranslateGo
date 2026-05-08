package com.example.lcb.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 历史翻译记录（Room 实体）。
 *
 * - 每次翻译完成后写入一条
 * - [isFavorite] 用于"收藏"五角星状态
 * - 列表按 [createdAt] 倒序展示（最新的在最上面）
 */
@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sourceLangCode: String,        // 存 Language.code（zh-CN 等）
    val targetLangCode: String,
    val sourceText: String,
    val translatedText: String,
    val transliteration: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
