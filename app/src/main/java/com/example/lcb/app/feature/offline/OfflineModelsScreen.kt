package com.example.lcb.app.feature.offline

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.translator.MlKitModelManager
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.DownloadStatusRow
import com.example.lcb.app.ui.components.DownloadStatus
import com.example.lcb.app.ui.components.ToggleCard
import com.example.lcb.app.ui.theme.InputShape
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OfflineUiState(
    val offlineEnabled: Boolean = false,
    val downloaded: Set<Language> = emptySet(),
    val downloading: Set<Language> = emptySet(),
)

class OfflineModelsViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = ServiceLocator.settings(application)
    private val manager: MlKitModelManager = ServiceLocator.modelManager()

    private val _downloaded = MutableStateFlow<Set<Language>>(emptySet())

    val uiState = kotlinx.coroutines.flow.combine(
        settings.offlineMode,
        _downloaded.asStateFlow(),
        manager.downloadingLanguages,
    ) { offline, downloaded, downloading ->
        OfflineUiState(offline, downloaded, downloading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OfflineUiState(),
    )

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        runCatching { manager.downloadedLanguages() }
            .onSuccess { _downloaded.value = it }
    }

    fun setOfflineEnabled(enabled: Boolean) = viewModelScope.launch {
        settings.setOfflineMode(enabled)
    }

    fun download(lang: Language) = viewModelScope.launch {
        runCatching { manager.downloadModel(lang) }
            .onSuccess { _downloaded.update { it + lang } }
    }

    fun delete(lang: Language) = viewModelScope.launch {
        runCatching { manager.deleteModel(lang) }
            .onSuccess { _downloaded.update { it - lang } }
    }
}

/** 离线模型下载管理页（Figma 17012:660）。 */
@Composable
fun OfflineModelsScreen(
    onBack: () -> Unit,
    viewModel: OfflineModelsViewModel = viewModel(),
) {
    val palette = LocalTranslateGoPalette.current
    val state by viewModel.uiState.collectAsState()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.refresh() }

    val all = Language.entries.toList()
    val filtered = if (query.isBlank()) all
    else all.filter { it.displayName.contains(query, true) || it.nativeName.contains(query, true) }

    val recent = filtered.filter { it in state.downloaded }
    val others = filtered.filter { it !in state.downloaded }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_offline_models_title), onBack = onBack)

        // 顶部开关卡
        ToggleCard(
            title = stringResource(R.string.offline_toggle_title),
            subtitle = stringResource(R.string.offline_toggle_subtitle),
            icon = Icons.Filled.Flight,
            checked = state.offlineEnabled,
            onCheckedChange = viewModel::setOfflineEnabled,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        // 搜索框
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(48.dp)
                .border(1.dp, MaterialTheme.colorScheme.primary, InputShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.picker_search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPlaceholder,
                        )
                    }
                    inner()
                },
            )
        }

        Spacer(Modifier.size(8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (recent.isNotEmpty()) {
                item {
                    SectionTitle(stringResource(R.string.offline_section_recently_used))
                }
                items(recent, key = { "rec_${it.code}" }) { lang ->
                    DownloadStatusRow(
                        label = lang.displayName,
                        status = DownloadStatus.Downloaded,
                        onClick = { viewModel.delete(lang) },
                    )
                }
            }
            item {
                SectionTitle(stringResource(R.string.offline_section_all_languages))
            }
            items(others, key = { "all_${it.code}" }) { lang ->
                val status = when {
                    lang in state.downloading -> DownloadStatus.Downloading
                    lang in state.downloaded -> DownloadStatus.Downloaded
                    else -> DownloadStatus.NotDownloaded
                }
                DownloadStatusRow(
                    label = lang.displayName,
                    status = status,
                    onClick = {
                        when (status) {
                            DownloadStatus.NotDownloaded -> viewModel.download(lang)
                            DownloadStatus.Downloaded -> viewModel.delete(lang)
                            DownloadStatus.Downloading -> Unit
                        }
                    },
                )
            }
            item { Spacer(Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val palette = LocalTranslateGoPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = palette.textPrimary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}
