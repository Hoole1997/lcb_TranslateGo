package com.example.lcb.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.utils.AppLocaleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 顶层 DataStore 委托：每个 Context 共享同一个 DataStore。
 */
private val Context.settingsDataStore by preferencesDataStore(name = "translatego_settings")

/**
 * 设置仓库：封装所有"轻量持久化配置"的读写。
 *
 * 当前管理：
 *  - 当前选择的源语言 / 目标语言
 *  - 是否启用离线翻译
 *  - App 内语言（用于切换界面文案）
 */
class SettingsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.settingsDataStore

    // —— 读取 ——

    /** 当前源语言（默认英文） */
    val sourceLanguage: Flow<Language> = dataStore.data.map { prefs ->
        val saved = prefs[KEY_SOURCE_LANG]
        if (saved == null) Language.DEFAULT_SOURCE else Language.fromCode(saved)
    }

    /** 当前目标语言（默认中文） */
    val targetLanguage: Flow<Language> = dataStore.data.map { prefs ->
        val saved = prefs[KEY_TARGET_LANG]
        if (saved == null) Language.DEFAULT_TARGET else Language.fromCode(saved)
    }

    /** 是否启用离线模式（开启后优先走 ML Kit） */
    val offlineMode: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_OFFLINE_MODE] ?: false
    }

    /** App 内 UI 语言（BCP-47 tag），未设置返回 null 表示跟随系统 */
    val appLocaleTag: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_APP_LOCALE]
    }

    /** 用于 MyMemory 在线翻译额度识别的联系邮箱。 */
    val translationEmail: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_TRANSLATION_EMAIL]
    }

    // —— 写入 ——

    suspend fun setSourceLanguage(lang: Language) {
        dataStore.edit { it[KEY_SOURCE_LANG] = lang.code }
    }

    suspend fun setTargetLanguage(lang: Language) {
        dataStore.edit { it[KEY_TARGET_LANG] = lang.code }
    }

    /** 一次性交换源语言和目标语言（首页中间的 swap 按钮） */
    suspend fun swapLanguages() {
        dataStore.edit { prefs ->
            val src = prefs[KEY_SOURCE_LANG] ?: Language.DEFAULT_SOURCE.code
            val tgt = prefs[KEY_TARGET_LANG] ?: Language.DEFAULT_TARGET.code
            prefs[KEY_SOURCE_LANG] = tgt
            prefs[KEY_TARGET_LANG] = src
        }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        dataStore.edit { it[KEY_OFFLINE_MODE] = enabled }
    }

    suspend fun setAppLocaleTag(tag: String?) {
        AppLocaleManager.setApplicationLocale(appContext, tag)
        dataStore.edit { prefs ->
            if (tag.isNullOrEmpty()) prefs.remove(KEY_APP_LOCALE) else prefs[KEY_APP_LOCALE] = tag
        }
    }

    suspend fun setTranslationEmail(email: String?) {
        dataStore.edit { prefs ->
            val normalized = email?.trim().orEmpty()
            if (normalized.isEmpty()) {
                prefs.remove(KEY_TRANSLATION_EMAIL)
            } else {
                prefs[KEY_TRANSLATION_EMAIL] = normalized
            }
        }
    }

    private companion object {
        val KEY_SOURCE_LANG = stringPreferencesKey("source_lang")
        val KEY_TARGET_LANG = stringPreferencesKey("target_lang")
        val KEY_OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val KEY_APP_LOCALE = stringPreferencesKey("app_locale")
        val KEY_TRANSLATION_EMAIL = stringPreferencesKey("translation_email")
    }
}
