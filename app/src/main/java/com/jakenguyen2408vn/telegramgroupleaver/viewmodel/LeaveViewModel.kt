package com.jakenguyen2408vn.telegramgroupleaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakenguyen2408vn.telegramgroupleaver.data.LeaveEvent
import com.jakenguyen2408vn.telegramgroupleaver.data.LeaveStatus
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramGroup
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LeaveItemState(
    val groupId: Long,
    val groupName: String,
    val status: LeaveStatus?,
    val index: Int,
)

data class LeaveUiState(
    val isRunning: Boolean = false,
    val isDone: Boolean = false,
    val items: List<LeaveItemState> = emptyList(),
    val successCount: Int = 0,
    val failCount: Int = 0,
    val total: Int = 0,
    val batchPauseSeconds: Int = 0,
    val currentIndex: Int = 0,
)

class LeaveViewModel(private val repo: TelegramRepository) : ViewModel() {

    private val _state = MutableStateFlow(LeaveUiState())
    val state: StateFlow<LeaveUiState> = _state

    fun startLeaving(groups: List<TelegramGroup>) {
        _state.value = LeaveUiState(
            isRunning = true,
            total = groups.size,
            items = groups.mapIndexed { i, g -> LeaveItemState(g.id, g.name, null, i + 1) }
        )

        viewModelScope.launch {
            repo.leaveGroups(groups).collect { event ->
                when (event) {
                    is LeaveEvent.Progress -> {
                        val updatedItems = _state.value.items.map {
                            if (it.groupId == event.groupId) it.copy(status = event.status) else it
                        }
                        _state.value = _state.value.copy(
                            items = updatedItems,
                            successCount = event.successCount,
                            failCount = event.failCount,
                            currentIndex = event.index,
                            batchPauseSeconds = 0,
                        )
                    }
                    is LeaveEvent.BatchPause -> {
                        _state.value = _state.value.copy(
                            batchPauseSeconds = event.waitSeconds,
                            successCount = event.successCount,
                            failCount = event.failCount,
                        )
                    }
                    is LeaveEvent.Done -> {
                        _state.value = _state.value.copy(
                            isRunning = false,
                            isDone = true,
                            successCount = event.successCount,
                            failCount = event.failCount,
                            batchPauseSeconds = 0,
                        )
                    }
                }
            }
        }
    }
}
