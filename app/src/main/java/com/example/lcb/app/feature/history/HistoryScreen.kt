package com.example.lcb.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.ad.AdPositions
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.BusinessNativeAd
import com.example.lcb.app.ui.components.ConfirmDialog
import com.example.lcb.app.ui.components.EmptyStateView
import com.example.lcb.app.ui.components.HistoryListItem
import com.example.lcb.app.ui.components.HistoryRowDivider
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette

/**
 * 翻译历史页（Figma 17015:1966 / 2018 / 2119 / 2064 四态合并）。
 *
 * 普通态：列表 + 顶栏右侧"Edit"按钮
 * 编辑态：列表项右侧变复选框，"Edit" → 红色"Delete"
 * 点 Delete → 弹确认对话框
 * 列表为空 → 渲染 EmptyStateView
 */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    HistoryListContent(
        title = stringResource(R.string.screen_history_title),
        state = state,
        showNativeAd = true,
        nativeAdKeyPrefix = "history",
        onBack = onBack,
        onToggleEditMode = viewModel::toggleEditMode,
        onRequestDelete = viewModel::requestDelete,
        onToggleFavorite = viewModel::toggleFavorite,
        onToggleSelect = viewModel::toggleSelect,
        onConfirmDelete = viewModel::confirmDelete,
        onCancelDelete = viewModel::cancelDelete,
    )
}

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    HistoryListContent(
        title = stringResource(R.string.drawer_quick_favorite),
        state = state,
        showNativeAd = false,
        nativeAdKeyPrefix = "favorites",
        onBack = onBack,
        onToggleEditMode = viewModel::toggleEditMode,
        onRequestDelete = viewModel::requestDelete,
        onToggleFavorite = viewModel::toggleFavorite,
        onToggleSelect = viewModel::toggleSelect,
        onConfirmDelete = viewModel::confirmDelete,
        onCancelDelete = viewModel::cancelDelete,
    )
}

@Composable
private fun HistoryListContent(
    title: String,
    state: HistoryUiState,
    showNativeAd: Boolean,
    nativeAdKeyPrefix: String,
    onBack: () -> Unit,
    onToggleEditMode: () -> Unit,
    onRequestDelete: () -> Unit,
    onToggleFavorite: (com.example.lcb.app.data.db.HistoryEntity) -> Unit,
    onToggleSelect: (Long) -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(
            title = title,
            onBack = onBack,
            trailing = {
                if (state.items.isEmpty()) return@AppTopBar
                if (state.editMode) {
                    Text(
                        text = stringResource(R.string.btn_delete),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.dangerRed,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clickable { onRequestDelete() },
                    )
                } else {
                    Text(
                        text = stringResource(R.string.btn_edit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clickable { onToggleEditMode() },
                    )
                }
            },
        )

        if (state.items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                EmptyStateView()
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                itemsIndexed(state.items, key = { _, item -> item.id }) { index, item ->
                    HistoryListItem(
                        item = item,
                        editMode = state.editMode,
                        selected = item.id in state.selectedIds,
                        onClick = { /* 暂不进入详情，后续可加 */ },
                        onToggleFavorite = { onToggleFavorite(item) },
                        onToggleSelect = { onToggleSelect(item.id) },
                    )
                    HistoryRowDivider()
                    if (showNativeAd && !state.editMode && state.items.size >= 5 && index == 2) {
                        BusinessNativeAd(
                            position = AdPositions.HISTORY_LIST,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            adKey = "${nativeAdKeyPrefix}_${state.items.size}",
                        )
                        HistoryRowDivider()
                    }
                }
            }
        }
    }

    if (state.showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.history_dialog_tips_title),
            message = stringResource(R.string.history_dialog_delete_message),
            confirmText = stringResource(R.string.btn_confirm),
            cancelText = stringResource(R.string.btn_cancel),
            onConfirm = onConfirmDelete,
            onCancel = onCancelDelete,
        )
    }
}
