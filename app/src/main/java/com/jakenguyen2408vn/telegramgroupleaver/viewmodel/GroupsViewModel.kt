package com.jakenguyen2408vn.telegramgroupleaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramGroup
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class GroupsUiState(
    val isLoading: Boolean = false,
    val groups: List<TelegramGroup> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val searchQuery: String = "",
    val error: String? = null,
)

class GroupsViewModel(private val repo: TelegramRepository) : ViewModel() {

    private val _allGroups = MutableStateFlow<List<TelegramGroup>>(emptyList())
    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val state: StateFlow<GroupsUiState> = combine(
        _allGroups, _selectedIds, _searchQuery, _isLoading, _error
    ) { groups, selected, query, loading, error ->
        val filtered = if (query.isBlank()) groups
        else groups.filter { it.name.contains(query, ignoreCase = true) }
        GroupsUiState(loading, filtered, selected, query, error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GroupsUiState(isLoading = true))

    fun loadGroups() {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            repo.getGroups()
                .onSuccess { _allGroups.value = it }
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun toggleSelection(id: Long) {
        val current = _selectedIds.value.toMutableSet()
        if (current.contains(id)) current.remove(id) else current.add(id)
        _selectedIds.value = current
    }

    fun selectAll() {
        _selectedIds.value = _allGroups.value.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }

    fun setSearch(query: String) {
        _searchQuery.value = query
    }

    fun getSelectedGroups(): List<TelegramGroup> =
        _allGroups.value.filter { _selectedIds.value.contains(it.id) }

    fun clearError() {
        _error.value = null
    }
}
