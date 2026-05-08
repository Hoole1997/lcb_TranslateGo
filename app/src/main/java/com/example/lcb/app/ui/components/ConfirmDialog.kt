package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.lcb.app.ui.theme.ButtonShape
import com.example.lcb.app.ui.theme.CardShape
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 通用确认对话框。
 *
 * 对应 Figma 17015:2119 (历史记录删除确认)。视觉特征：
 *  - 顶部居中悬浮一个蓝色圆形铃铛图标，下半部嵌入到白色卡里
 *  - 标题 "Tips" / 描述 / 底部 "Cancel" + "Confirm" 双按钮
 */
@Composable
fun ConfirmDialog(
    title: String = "Tips",
    message: String,
    confirmText: String = "Confirm",
    cancelText: String = "Cancel",
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val palette = LocalTranslateGoPalette.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            // 卡片本体
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp), // 给顶部铃铛留出露出空间
                color = MaterialTheme.colorScheme.background,
                shape = CardShape,
                tonalElevation = 0.dp,
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 36.dp, bottom = 16.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DialogTextButton(
                            text = cancelText,
                            modifier = Modifier.weight(1f),
                            backgroundColor = palette.divider,
                            textColor = palette.textSecondary,
                            onClick = onCancel,
                        )
                        DialogTextButton(
                            text = confirmText,
                            modifier = Modifier.weight(1f),
                            backgroundColor = MaterialTheme.colorScheme.primary,
                            textColor = Color.White,
                            onClick = onConfirm,
                        )
                    }
                }
            }
            // 顶部铃铛圆图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .align(Alignment.TopCenter),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun DialogTextButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .background(backgroundColor, ButtonShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = textColor)
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfirmDialogPreview() {
    TranslateGoTheme {
        ConfirmDialog(
            message = "Are you sure you want to delete this data?",
            onConfirm = {},
            onCancel = {},
        )
    }
}
