package com.example.lcb.app.di

import android.content.Context
import com.example.lcb.app.data.db.AppDatabase
import com.example.lcb.app.data.db.HistoryDao
import com.example.lcb.app.data.prefs.SettingsRepository
import com.example.lcb.app.data.remote.RetrofitFactory
import com.example.lcb.app.data.repo.TranslationRepository
import com.example.lcb.app.domain.translator.CompositeTranslator
import com.example.lcb.app.domain.translator.MlKitModelManager
import com.example.lcb.app.domain.translator.OfflineTranslator
import com.example.lcb.app.domain.translator.OnlineTranslator
import com.example.lcb.app.domain.translator.TranslatorEngine
import com.example.lcb.app.domain.tts.TtsManager
import kotlinx.coroutines.flow.first

/**
 * 极简服务定位器（不引入 Hilt，保持简单可维护）。
 *
 * 用法：在 ViewModel 或 Composable 里 `ServiceLocator.translationRepository(ctx)` 即可。
 * 单例对象内部用 lazy 缓存，跨进程后 Application 重建会重新创建。
 */
object ServiceLocator {

    @Volatile private var database: AppDatabase? = null
    @Volatile private var settings: SettingsRepository? = null
    @Volatile private var translator: TranslatorEngine? = null
    @Volatile private var modelManager: MlKitModelManager? = null
    @Volatile private var tts: TtsManager? = null
    @Volatile private var repo: TranslationRepository? = null

    fun database(context: Context): AppDatabase =
        database ?: synchronized(this) {
            database ?: AppDatabase.getInstance(context).also { database = it }
        }

    fun historyDao(context: Context): HistoryDao = database(context).historyDao()

    fun settings(context: Context): SettingsRepository =
        settings ?: synchronized(this) {
            settings ?: SettingsRepository(context).also { settings = it }
        }

    fun modelManager(): MlKitModelManager =
        modelManager ?: synchronized(this) {
            modelManager ?: MlKitModelManager().also { modelManager = it }
        }

    fun translator(context: Context): TranslatorEngine =
        translator ?: synchronized(this) {
            translator ?: run {
                val s = settings(context)
                val online = OnlineTranslator(
                    api = RetrofitFactory.myMemoryApi,
                    contactEmailProvider = { s.translationEmail.first() },
                )
                val offline = OfflineTranslator()
                CompositeTranslator(
                    context = context.applicationContext,
                    online = online,
                    offline = offline,
                    offlineModeProvider = { s.offlineMode.first() },
                )
            }.also { translator = it }
        }

    fun translationRepository(context: Context): TranslationRepository =
        repo ?: synchronized(this) {
            repo ?: TranslationRepository(
                translator = translator(context),
                historyDao = historyDao(context),
            ).also { repo = it }
        }

    fun ttsManager(context: Context): TtsManager =
        tts ?: synchronized(this) {
            tts ?: TtsManager(context).also { tts = it }
        }
}
