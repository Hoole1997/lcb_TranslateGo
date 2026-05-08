package com.example.lcb.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.LanguagePickerSheet
import com.example.lcb.app.ui.components.LanguageSelectorRow
import com.example.lcb.app.ui.components.VoiceFAB
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.PlaceholderTextStyle
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 首页（Figma 16956:3075）。
 *
 * 结构：
 *   AppTopBar(menu, title="TranslateGo")
 *   LanguageSelectorRow(source ⇄ target)
 *   ── 分割线 ──
 *   中部：可点击的占位文本"Type text to translate"，点击进入文本翻译页
 *   底部：VoiceFAB，点击进入语音翻译页
 *
 * @param onMenuClick 点击左上菜单（打开抽屉）
 * @param onTapInput 点击中部输入区
 * @param onTapVoice 点击底部 Voice FAB
 */
@Composable
fun HomeScreen(
    onMenuClick: () -> Unit,
    onTapInput: () -> Unit,
    onTapVoice: () -> Unit,
    showMenuHint: Boolean = false,
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val pickerData by viewModel.pickerData.collectAsState()
    val palette = LocalTranslateGoPalette.current

    var pickerForSource by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) { viewModel.refreshDownloadedModels() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(
            title = stringResource(R.string.app_name),
            onMenu = onMenuClick,
            showMenuHint = showMenuHint,
        )
        Spacer(Modifier.height(8.dp))
        LanguageSelectorRow(
            source = state.source,
            target = state.target,
            onPickSource = { pickerForSource = true },
            onPickTarget = { pickerForSource = false },
            onSwap = { viewModel.swap() },
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider)

        // 中部点击区
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clickable(onClick = onTapInput),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.home_input_placeholder),
                style = PlaceholderTextStyle,
                color = palette.textPlaceholder,
            )
        }

        // 底部麦克风 FAB
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            VoiceFAB(onClick = onTapVoice)
        }
    }

    pickerForSource?.let { isSource ->
        LanguagePickerSheet(
            visible = true,
            title = stringResource(
                if (isSource) R.string.picker_title_source else R.string.picker_title_target
            ),
            selected = if (isSource) state.source else state.target,
            offlineMode = pickerData.offlineMode,
            downloaded = pickerData.downloaded,
            downloading = pickerData.downloading,
            onPick = { lang ->
                if (isSource) viewModel.setSource(lang) else viewModel.setTarget(lang)
            },
            onRequestDownload = { viewModel.downloadModel(it) },
            onDismiss = { pickerForSource = null },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenPreview() {
    TranslateGoTheme {
        // 预览不依赖真实 ViewModel，跑不起来；仅展示用：
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            AppTopBar(title = stringResource(R.string.app_name), onMenu = {})
            LanguageSelectorRow(
                source = com.example.lcb.app.domain.model.Language.English,
                target = com.example.lcb.app.domain.model.Language.Korean,
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_input_placeholder),
                    style = PlaceholderTextStyle,
                    color = LocalTranslateGoPalette.current.textPlaceholder,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                VoiceFAB(onClick = {})
            }
        }
    }
}
