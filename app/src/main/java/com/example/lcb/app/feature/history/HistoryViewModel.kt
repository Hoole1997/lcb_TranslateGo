package com.example.lcb.app.feature.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lcb.app.data.db.HistoryEntity
import com.example.lcb.app.data.repo.TranslationRepository
import com.example.lcb.app.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val items: List<HistoryEntity> = emptyList(),
    val editMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val showDeleteDialog: Boolean = false,
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: TranslationRepository = ServiceLocator.translationRepository(application)

    private val editMode = MutableStateFlow(false)
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val showDeleteDialog = MutableStateFlow(false)

    val uiState: StateFlow<HistoryUiState> = combine(
        repo.histories,
        editMode,
        selectedIds,
        showDeleteDialog,
    ) { items, edit, selected, dialog ->
        HistoryUiState(
            items = items,
            editMode = edit,
            selectedIds = selected,
            showDeleteDialog = dialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = HistoryUiState(),
    )

    fun toggleEditMode() {
        editMode.update { !it }
        if (!editMode.value) selectedIds.value = emptySet()
    }

    fun toggleSelect(id: Long) {
        selectedIds.update { if (id in it) it - id else it + id }
    }

    fun toggleFavorite(item: HistoryEntity) = viewModelScope.launch {
        repo.toggleFavorite(item.id, !item.isFavorite)
    }

    fun requestDelete() {
        if (selectedIds.value.isNotEmpty()) showDeleteDialog.value = true
    }

    fun cancelDelete() {
        showDeleteDialog.value = false
    }

    fun confirmDelete() = viewModelScope.launch {
        val ids = selectedIds.value.toList()
        repo.deleteByIds(ids)
        selectedIds.value = emptySet()
        editMode.value = false
        showDeleteDialog.value = false
    }
}

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: TranslationRepository = ServiceLocator.translationRepository(application)
    private val editMode = MutableStateFlow(false)
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val showDeleteDialog = MutableStateFlow(false)

    val uiState: StateFlow<HistoryUiState> = combine(
        repo.favorites,
        editMode,
        selectedIds,
        showDeleteDialog,
    ) { items, edit, selected, dialog ->
        HistoryUiState(
            items = items,
            editMode = edit,
            selectedIds = selected,
            showDeleteDialog = dialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = HistoryUiState(),
    )

    fun toggleEditMode() {
        editMode.update { !it }
        if (!editMode.value) selectedIds.value = emptySet()
    }

    fun toggleSelect(id: Long) {
        selectedIds.update { if (id in it) it - id else it + id }
    }

    fun toggleFavorite(item: HistoryEntity) = viewModelScope.launch {
        repo.toggleFavorite(item.id, !item.isFavorite)
    }

    fun requestDelete() {
        if (selectedIds.value.isNotEmpty()) showDeleteDialog.value = true
    }

    fun cancelDelete() {
        showDeleteDialog.value = false
    }

    fun confirmDelete() = viewModelScope.launch {
        val ids = selectedIds.value.toList()
        repo.deleteByIds(ids)
        selectedIds.value = emptySet()
        editMode.value = false
        showDeleteDialog.value = false
    }
}
