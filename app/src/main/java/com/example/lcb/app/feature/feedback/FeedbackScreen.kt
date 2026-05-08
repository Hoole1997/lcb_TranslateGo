package com.example.lcb.app.feature.feedback

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.theme.ButtonShape
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette

/**
 * 反馈页：Figma 没专门给设计稿，先做一个基础版——
 * 大按钮调起邮件发送给 support 邮箱。后续可换成正式的反馈表单。
 */
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    val palette = LocalTranslateGoPalette.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_feedback_title), onBack = onBack)
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.feedback_description),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(48.dp)
                .background(MaterialTheme.colorScheme.primary, ButtonShape)
                .clickable {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:support@translatego.app")
                        putExtra(Intent.EXTRA_SUBJECT, "TranslateGo Feedback")
                    }
                    context.startActivity(Intent.createChooser(intent, "Send feedback"))
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.feedback_send_email),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
    }
}
