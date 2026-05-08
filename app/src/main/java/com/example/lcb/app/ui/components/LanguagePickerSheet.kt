package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.ui.theme.InputShape
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette

/**
 * 语言选择底部弹层。
 *
 * 离线模式下点击未下载的语言会先弹"是否下载模型"确认框；
 * 用户点确认后会触发 [onRequestDownload]，下载完成（语言进入 [downloaded]）后
 * 自动完成选择并关闭弹层。
 *
 * @param visible 是否展示
 * @param title 弹层标题（"选择源语言" / "选择目标语言"）
 * @param selected 当前已选中的语言（用于显示对勾）
 * @param offlineMode 是否处于离线模式 —— 决定下载校验是否启用
 * @param downloaded 已下载离线模型的语言集合
 * @param downloading 当前正在下载中的语言集合
 * @param onPick 用户最终选定一个可用语言时回调（可用 = 在线模式 或 已下载）
 * @param onRequestDownload 用户在弹框中确认下载时回调；调用方负责调 [com.example.lcb.app.domain.translator.MlKitModelManager.downloadModel]
 * @param onDismiss 关闭弹层
 */
@Composable
fun LanguagePickerSheet(
    visible: Boolean,
    title: String,
    selected: Language,
    offlineMode: Boolean,
    downloaded: Set<Language>,
    downloading: Set<Language>,
    onPick: (Language) -> Unit,
    onRequestDownload: (Language) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    val palette = LocalTranslateGoPalette.current
    val listState = rememberLazyListState()
    val sheetInteractionSource = remember { MutableInteractionSource() }

    var query by remember { mutableStateOf("") }
    var confirmFor by remember { mutableStateOf<Language?>(null) }
    // 用户确认下载后等待该语言下载完成再触发选定
    var pendingPick by remember { mutableStateOf<Language?>(null) }

    // 下载完成后自动完成选定
    LaunchedEffect(downloaded, pendingPick) {
        val p = pendingPick ?: return@LaunchedEffect
        if (p in downloaded) {
            onPick(p)
            pendingPick = null
            onDismiss()
        }
    }

    val all = remember { Language.entries.toList() }
    val filtered = remember(query) {
        if (query.isBlank()) {
            all
        } else {
            all.filter { it.displayName.contains(query, true) || it.nativeName.contains(query, true) }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(onClick = onDismiss),
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .clickable(
                        interactionSource = sheetInteractionSource,
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.background,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .pointerInput(onDismiss) {
                                detectVerticalDragGestures { change, dragAmount ->
                                    if (dragAmount > 12f) {
                                        change.consume()
                                        onDismiss()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .background(palette.divider, CircleShape),
                        )
                    }

                    LanguagePickerContent(
                        title = title,
                        selected = selected,
                        offlineMode = offlineMode,
                        downloaded = downloaded,
                        downloading = downloading,
                        query = query,
                        onQueryChange = { query = it },
                        filtered = filtered,
                        listState = listState,
                        onPick = onPick,
                        onRequestDownload = onRequestDownload,
                        onDismiss = onDismiss,
                        onPendingPick = { pendingPick = it },
                        onConfirmDownload = { confirmFor = it },
                    )
                }
            }
        }
    }

    confirmFor?.let { lang ->
        AlertDialog(
            onDismissRequest = { confirmFor = null },
            title = { Text(stringResource(R.string.dialog_download_model_title)) },
            text = {
                Text(stringResource(R.string.dialog_download_model_message, lang.displayName))
            },
            confirmButton = {
                TextButton(onClick = {
                    onRequestDownload(lang)
                    pendingPick = lang
                    confirmFor = null
                }) { Text(stringResource(R.string.btn_download)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmFor = null }) { Text(stringResource(R.string.btn_cancel)) }
            },
        )
    }
}

@Composable
private fun LanguagePickerContent(
    title: String,
    selected: Language,
    offlineMode: Boolean,
    downloaded: Set<Language>,
    downloading: Set<Language>,
    query: String,
    onQueryChange: (String) -> Unit,
    filtered: List<Language>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onPick: (Language) -> Unit,
    onRequestDownload: (Language) -> Unit,
    onDismiss: () -> Unit,
    onPendingPick: (Language) -> Unit,
    onConfirmDownload: (Language) -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )

        // 搜索框
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .border(1.dp, palette.divider, InputShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.size(8.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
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

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            items(filtered, key = { it.code }) { lang ->
                val status = when {
                    lang in downloading -> DownloadStatus.Downloading
                    lang in downloaded -> DownloadStatus.Downloaded
                    else -> DownloadStatus.NotDownloaded
                }
                LanguageRow(
                    language = lang,
                    isSelected = lang == selected,
                    offlineMode = offlineMode,
                    status = status,
                    onClick = {
                        when {
                            !offlineMode || lang in downloaded -> {
                                onPick(lang)
                                onDismiss()
                            }
                            lang in downloading -> {
                                onPendingPick(lang)
                            }
                            else -> onConfirmDownload(lang)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: Language,
    isSelected: Boolean,
    offlineMode: Boolean,
    status: DownloadStatus,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.padding(end = 12.dp)) {
            Text(
                text = language.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
            )
            if (language.displayName != language.nativeName) {
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // 离线模式下显示模型状态徽章
            if (offlineMode) {
                ModelStatusBadge(status = status)
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
                        .padding(2.dp),
                )
            }
        }
    }
}

@Composable
private fun ModelStatusBadge(status: DownloadStatus) {
    val palette = LocalTranslateGoPalette.current
    val (label, bg, fg) = when (status) {
        DownloadStatus.Downloaded -> Triple(
            stringResource(R.string.badge_downloaded),
            androidx.compose.ui.graphics.Color(0xFFE8F5E9),
            androidx.compose.ui.graphics.Color(0xFF2E7D32),
        )
        DownloadStatus.Downloading -> Triple(
            stringResource(R.string.badge_downloading),
            androidx.compose.ui.graphics.Color(0xFFFFF8E1),
            androidx.compose.ui.graphics.Color(0xFFB26A00),
        )
        DownloadStatus.NotDownloaded -> Triple(
            stringResource(R.string.badge_not_downloaded),
            palette.divider,
            palette.textSecondary,
        )
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        modifier = Modifier
            .background(bg, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
