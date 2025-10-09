package com.example.sporttrackermv

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.ActivityItem
import com.example.domain.repo.LocalActivityRepository
import com.example.domain.repo.RemoteActivityRepository
import com.example.sporttrackermv.utils.networkStatusFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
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
    @ApplicationContext private val context: Context,
    private val localRepo: LocalActivityRepository,
    private val remoteRepo: RemoteActivityRepository
): ViewModel() {

    val isOnline = context.networkStatusFlow()

    /************************************ Room variables ******************************************/
    private val _uiRoomState: StateFlow<ActivityRoomUiState> =
        localRepo.observeActivityItems()
            .map<List<ActivityItem>, ActivityRoomUiState> { list -> ActivityRoomUiState(items = list) }
            .catch { e -> emit(ActivityRoomUiState(error = e.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityRoomUiState()
            )
    val uiRoomState = _uiRoomState

    /************************************ Firebase Db variables ***********************************/
    private val _uiFirebaseState: StateFlow<ActivityRoomUiState> =
        remoteRepo.observeActivityItems()
            .map<List<ActivityItem>, ActivityRoomUiState> { list -> ActivityRoomUiState(items = list) }
            .catch { e -> emit(ActivityRoomUiState(error = e.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityRoomUiState()
            )
    val uiFirebaseState = _uiFirebaseState

    /************************************ All data ************************************************/
    private val _uiCombineState: StateFlow<ActivityRoomUiState> =
        combine(
            uiRoomState,
            uiFirebaseState
        ) { roomState, firebaseState ->
            val combined = (roomState.items + firebaseState.items)
                .sortedByDescending { it.createdAt }
            ActivityRoomUiState(items = combined)
        }
            .catch {  }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityRoomUiState()
            )
    val uiCombineState = _uiCombineState


    /** Save (insert/update) an item into Room */
    fun upsertActivityItem(
        activity: ActivityItem
    ) {
        viewModelScope.launch {
            runCatching {
                // minimal validation example
//                require(id.isNotBlank()) { "id is blank" }
                localRepo.upsert(activity)
            }.onFailure {
                println()
                // optional: emit a one-off error via another flow (e.g., MutableSharedFlow)
                // or keep a separate mutable state if you prefer
            }
        }
    }

    /** Delete an item from Room by id */
    fun deleteById(id: String) {
        viewModelScope.launch {
            runCatching { localRepo.deleteById(id) }
        }
    }

    fun saveRemote(activity: ActivityItem) {
        viewModelScope.launch {
            Log.d("FB", "saveRemote() called: $activity")
            try {
                remoteRepo.put(activity)
            } catch (e: Exception) {
            }
        }
    }

    fun saveTo(
        activity: ActivityItem
    ) {
        viewModelScope.launch {
            if (activity.savedRemote) {
                try {
                    remoteRepo.put(activity)
                } catch (e: Exception) {
                }
            } else {
                try {
                    localRepo.upsert(item = activity)
                } catch (e: Exception) {

                }
            }
        }
    }
}