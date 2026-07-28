package com.example.lcb.app.feature.translate

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.ad.AdPositions
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.BusinessNativeAd
import com.example.lcb.app.ui.components.LanguagePickerSheet
import com.example.lcb.app.ui.components.LanguageSelectorRow
import com.example.lcb.app.ui.components.TranslationResultCard
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette

/**
 * 文本翻译页（Figma 16960:3119/3300/3383 三态合并）。
 *
 * 状态：
 *  - 输入中（Idle/Loading）：上方显示输入框 + 占位符
 *  - 翻译完成（Success）：上方折叠输入框，中间显示双语结果卡 + 反馈按钮
 *  - 错误：错误文案 + 重试入口（直接重新输入即可）
 */
@Composable
fun TextTranslateScreen(
    onBack: () -> Unit,
    viewModel: TranslateViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val pickerData by viewModel.pickerData.collectAsState()
    val palette = LocalTranslateGoPalette.current
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }

    // TTS 当前是否在播放（用于切换播放图标高亮）
    val tts = remember { ServiceLocator.ttsManager(context) }
    val isSpeaking by tts.isSpeaking.collectAsState()

    // 语言选择弹层：null=不显示, true=选源, false=选目标
    var pickerForSource by remember { mutableStateOf<Boolean?>(null) }

    // 进入页面自动聚焦输入框 → 弹键盘
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        viewModel.refreshDownloadedModels()
    }

    // TTS 失败提示（语言数据缺失/引擎不可用等）
    LaunchedEffect(tts) {
        tts.errors.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_text_translate_title), onBack = onBack)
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // —— 上方原文输入区 ——
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text(
                    text = state.source.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(8.dp))
                BasicTextField(
                    value = state.inputText,
                    onValueChange = viewModel::updateInput,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        if (state.inputText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.home_input_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textPlaceholder,
                            )
                        }
                        inner()
                    },
                )
            }

            HorizontalDivider(color = palette.divider)

            // —— 中部状态切换 ——
            when (val phase = state.phase) {
                TranslateUiPhase.Idle -> Unit

                TranslateUiPhase.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(strokeWidth = 2.dp) }

                is TranslateUiPhase.Error -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = phase.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.dangerRed,
                    )
                }

                is TranslateUiPhase.Success -> {
                    Spacer(Modifier.height(16.dp))
                    TranslationResultCard(
                        result = phase.result,
                        isSpeaking = isSpeaking,
                        isFavorite = state.isFavorite,
                        onSpeakSource = {
                            tts.speak(phase.result.sourceText, phase.result.sourceLanguage)
                        },
                        onCopySource = { copyToClipboard(context, phase.result.sourceText) },
                        onSpeak = {
                            if (isSpeaking) tts.stop()
                            else tts.speak(phase.result.translatedText, phase.result.targetLanguage)
                        },
                        onCopy = { copyToClipboard(context, phase.result.translatedText) },
                        onFavorite = { viewModel.toggleFavorite() },
                        onShare = { shareText(context, phase.result.translatedText) },
                        onDismiss = { viewModel.clear() },
                    )
                    Spacer(Modifier.height(16.dp))
                    BusinessNativeAd(
                        position = AdPositions.TEXT_TRANSLATE_RESULT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        adKey = phase.historyId ?: phase.result.translatedText,
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    // —— 语言选择弹层 ——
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
                if (isSource) viewModel.pickSource(lang) else viewModel.pickTarget(lang)
            },
            onRequestDownload = { viewModel.downloadModel(it) },
            onDismiss = { pickerForSource = null },
        )
    }
}

// —— 工具函数 ——

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("translation", text))
}

private fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share"))
}
