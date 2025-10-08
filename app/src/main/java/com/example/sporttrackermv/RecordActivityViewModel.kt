package com.example.sporttrackermv

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.ActivityItem
import com.example.domain.repo.LocalActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActivityRoomUiState(
    val items: List<ActivityItem> = emptyList(),
    val isSaving: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RecordActivityViewModel @Inject constructor(
    private val localRepo: LocalActivityRepository
): ViewModel() {

    private val _uiState: StateFlow<ActivityRoomUiState> =
        localRepo.observeActivityItems()
            .map<List<ActivityItem>, ActivityRoomUiState> { list -> ActivityRoomUiState(items = list) }
            .catch { e -> emit(ActivityRoomUiState(error = e.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityRoomUiState()
            )
    val uiState = _uiState

    /** Save (insert/update) an item into Room */
    fun upsertActivityItem(
        activityName: String,
        place: String,
        duration: String
        //updatedAt: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            runCatching {
                // minimal validation example
//                require(id.isNotBlank()) { "id is blank" }
                localRepo.upsert(
                    ActivityItem(
                        activityName = activityName,
                        place = place,
                        duration = duration
                    )
                )
            }.onFailure {
                println()
                // optional: emit a one-off error via another flow (e.g., MutableSharedFlow)
                // or keep a separate mutable state if you prefer
            }
        }
    }

    /** Delete an item from Room by id */
    fun deleteById(id: Long) {
        viewModelScope.launch {
            runCatching { localRepo.deleteById(id) }
        }
    }
}