package com.example.lcb.app.domain.translator

import com.example.lcb.app.domain.model.Language
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * ML Kit 离线翻译模型管理。
 * 给"离线模式翻译模型下载管理"页面用。
 *
 * 功能：
 *  - 列出已下载的语言（[downloadedLanguages]）
 *  - 触发某种语言的下载（[downloadModel]）并通过 [downloadingLanguages] 暴露下载中状态
 *  - 删除已下载的模型（[deleteModel]）
 */
class MlKitModelManager(
    private val requireWifi: Boolean = true,
) {

    private val remoteManager: RemoteModelManager = RemoteModelManager.getInstance()

    private val _downloadingLanguages = MutableStateFlow<Set<Language>>(emptySet())
    val downloadingLanguages: Flow<Set<Language>> = _downloadingLanguages.asStateFlow()

    /**
     * 查询当前已下载的所有翻译模型，转换为 [Language] 集合。
     * （ML Kit 自身按 mlkitCode 标识模型，这里反查回 [Language]）
     */
    suspend fun downloadedLanguages(): Set<Language> {
        val models = remoteManager.getDownloadedModels(TranslateRemoteModel::class.java).await()
        return models.mapNotNull { model -> Language.fromMlkitCode(model.language) }.toSet()
    }

    /**
     * 下载某种语言的翻译模型。
     * 注意：ML Kit 翻译模型是双向的，downloads("en") 后 en→其他、其他→en 都能用。
     */
    suspend fun downloadModel(language: Language) {
        _downloadingLanguages.update { it + language }
        try {
            val model = TranslateRemoteModel.Builder(language.mlkitCode).build()
            val conditions = DownloadConditions.Builder()
                .apply { if (requireWifi) requireWifi() }
                .build()
            remoteManager.download(model, conditions).awaitUnit()
        } finally {
            _downloadingLanguages.update { it - language }
        }
    }

    /** 删除某种语言的翻译模型。 */
    suspend fun deleteModel(language: Language) {
        val model = TranslateRemoteModel.Builder(language.mlkitCode).build()
        remoteManager.deleteDownloadedModel(model).awaitUnit()
    }
}

// —— Task → suspend 适配（与 OfflineTranslator 内的私有版本职责相同；模块内复用一份） ——

private suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }

private suspend fun com.google.android.gms.tasks.Task<Void>.awaitUnit() {
    suspendCancellableCoroutine<Unit> { cont ->
        addOnSuccessListener { cont.resume(Unit) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }
}
