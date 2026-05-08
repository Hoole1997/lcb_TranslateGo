package com.example.lcb.app.domain.translator

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult

/**
 * 组合翻译器：根据"是否开启离线 / 网络是否可用"自动选择具体实现。
 *
 * 决策表：
 *
 * | 离线开关 | 有网络 | 决策 |
 * |---------|--------|------|
 * | 开启     | -      | **严格走离线**，失败直接抛错（不回退到在线） |
 * | 关闭     | 有     | **严格走在线**，失败直接抛错（不回退到离线） |
 * | 关闭     | 无     | 直接提示网络不可用 |
 *
 * 之所以"开启离线"时不再回退到在线，是因为用户主动选择了离线模式，
 * 任何静默的网络回退都会让"我现在是不是真的离线"无法验证。
 * 同理，关闭离线时也不静默回退到 ML Kit，避免用户输入中看到"离线翻译失败"。
 */
class CompositeTranslator(
    private val context: Context,
    private val online: TranslatorEngine,
    private val offline: TranslatorEngine,
    /** 提供"当前用户是否开启离线模式"，由上层注入（一般是 SettingsRepository） */
    private val offlineModeProvider: suspend () -> Boolean,
) : TranslatorEngine {

    override suspend fun isAvailable(source: Language, target: Language): Boolean = true

    override suspend fun translate(
        source: Language,
        target: Language,
        text: String,
    ): TranslationResult {
        val userPreferOffline = offlineModeProvider()
        val networkUp = isNetworkAvailable()

        return when {
            // 用户主动开启离线：严格走离线，不回退
            userPreferOffline -> {
                Log.i(TAG, "engine=offline reason=user_pref source=${source.code} target=${target.code}")
                val result = offline.translate(source, target, text)
                Log.i(TAG, "result fromOffline=${result.fromOffline}")
                result
            }
            // 关闭离线但没网：不静默走离线，避免未开启离线时触发模型下载/离线错误
            !networkUp -> {
                Log.i(TAG, "engine=none reason=no_network source=${source.code} target=${target.code}")
                throw TranslateException(R.string.err_translate_network_unavailable)
            }
            // 关闭离线且有网：严格走在线，不回退离线
            else -> {
                Log.i(TAG, "engine=online reason=user_pref source=${source.code} target=${target.code}")
                online.translate(source, target, text)
                    .also { Log.i(TAG, "result fromOffline=${it.fromOffline}") }
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private companion object {
        const val TAG = "TranslateGo/Engine"
    }
}
