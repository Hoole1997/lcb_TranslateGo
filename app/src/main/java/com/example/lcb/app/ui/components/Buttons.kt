package com.example.lcb.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 圆形图标按钮（用于翻译结果卡里的 TTS / 复制 / 收藏 / 分享 / 关闭）。
 *
 * - 默认态：白底 + 浅灰边框 + 灰色图标
 * - 激活态：[active] = true 时切换为蓝底白图标（用于 TTS 播放中等场景）
 */
@Composable
fun ActionIconButton(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    activeTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    val bg = if (active) activeTint else MaterialTheme.colorScheme.background
    val tint = if (active) Color.White else palette.textSecondary
    Box(
        modifier = modifier
            .size(40.dp)
            .background(bg, CircleShape)
            .border(
                width = 1.dp,
                color = if (active) activeTint else palette.divider,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * 首页底部的"Voice"悬浮按钮：92dp 蓝色实心圆 + 麦克风图标 + 下方"Voice"文字标签。
 */
@Composable
fun VoiceFAB(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(92.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.cd_voice_fab),
                tint = Color.White,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.voice_button_label),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

/**
 * 语音翻译页底部的"波形"按钮：蓝色实心圆 + 波形图标，监听中加一圈呼吸动画。
 *
 * 对应 Figma 16964:4047 底部按钮。
 */
@Composable
fun VoiceWaveButton(
    isListening: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val outerAlpha = if (isListening) pulse * 0.4f else 0.18f
    val outerScale = if (isListening) pulse else 1f

    Box(
        modifier = modifier.size(92.dp),
        contentAlignment = Alignment.Center,
    ) {
        // 外层呼吸圆
        Box(
            modifier = Modifier
                .size((92 * outerScale).dp)
                .alpha(outerAlpha)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
        // 内层实心按钮
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = stringResource(
                    if (isListening) R.string.cd_listening else R.string.cd_tap_to_speak
                ),
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

/**
 * 反馈按钮（Good/Bad），底部圆角胶囊带边框。
 */
@Composable
fun FeedbackPill(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .height(36.dp)
            .border(BorderStroke(1.dp, palette.divider), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ButtonsPreview() {
    TranslateGoTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VoiceFAB(onClick = {})
            Spacer(Modifier.width(8.dp))
            VoiceWaveButton(isListening = true, onClick = {})
        }
    }
}
