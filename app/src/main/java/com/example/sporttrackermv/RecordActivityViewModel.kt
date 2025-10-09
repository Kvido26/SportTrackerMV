package com.example.sporttrackermv

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.ActivityItem
import com.example.domain.repo.LocalActivityRepository
import com.example.domain.repo.RemoteActivityRepository
import com.example.sporttrackermv.utils.networkStatusFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActivityUiState(
    val items: List<ActivityItem> = emptyList(),
    val isSaving: Boolean = false,
    val error: String? = null
)

enum class ActivityFilter(val title: String) { All("All"), Remote("Remote"), Local("Local") }

@HiltViewModel
class RecordActivityViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val localRepo: LocalActivityRepository,
    private val remoteRepo: RemoteActivityRepository
): ViewModel() {

    val isOnline = context.networkStatusFlow()

    /************************************ Room variables ******************************************/
    private val _uiRoomState: StateFlow<ActivityUiState> =
        localRepo.observeActivityItems()
            .map<List<ActivityItem>, ActivityUiState> { list -> ActivityUiState(items = list) }
            .catch { e -> emit(ActivityUiState(error = e.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityUiState()
            )
    val uiRoomState = _uiRoomState

    /************************************ Firebase Db variables ***********************************/
    private val _uiFirebaseState: StateFlow<ActivityUiState> =
        remoteRepo.observeActivityItems()
            .map<List<ActivityItem>, ActivityUiState> { list -> ActivityUiState(items = list) }
            .catch { e -> emit(ActivityUiState(error = e.message ?: "Unknown error")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityUiState()
            )
    val uiFirebaseState = _uiFirebaseState

    /************************************ All data ************************************************/
    private val _uiCombineState: StateFlow<ActivityUiState> =
        combine(
            uiRoomState,
            uiFirebaseState
        ) { roomState, firebaseState ->
            val combined = (roomState.items + firebaseState.items)
                .sortedByDescending { it.createdAt }
            ActivityUiState(items = combined)
        }
            .catch {  }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityUiState()
            )
    val uiCombineState = _uiCombineState

    /************************************ Filter variables ****************************************/
    private val _filter = MutableStateFlow(ActivityFilter.All)
    val filter: StateFlow<ActivityFilter> = _filter

    fun setFilter(f: ActivityFilter) { _filter.value = f }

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
