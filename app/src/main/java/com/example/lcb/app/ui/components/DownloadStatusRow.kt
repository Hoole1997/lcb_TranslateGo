package com.example.lcb.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/** 下载状态。 */
enum class DownloadStatus { NotDownloaded, Downloading, Downloaded }

/**
 * 离线模型管理页的单行（Figma 17012:660）。
 *
 *  - 未下载：右侧显示空云朵下载图标
 *  - 下载中：右侧显示菊花进度
 *  - 已下载：右侧显示对勾
 */
@Composable
fun DownloadStatusRow(
    label: String,
    status: DownloadStatus,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
        )

        when (status) {
            DownloadStatus.NotDownloaded -> Icon(
                imageVector = Icons.Filled.CloudDownload,
                contentDescription = "Download",
                tint = palette.textSecondary,
                modifier = Modifier.size(22.dp),
            )
            DownloadStatus.Downloading -> CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            DownloadStatus.Downloaded -> Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Downloaded",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DownloadStatusRowPreview() {
    TranslateGoTheme {
        androidx.compose.foundation.layout.Column {
            DownloadStatusRow(label = "Danish", status = DownloadStatus.NotDownloaded)
            DownloadStatusRow(label = "English", status = DownloadStatus.Downloading)
            DownloadStatusRow(label = "Vietnamese", status = DownloadStatus.Downloaded)
        }
    }
}
