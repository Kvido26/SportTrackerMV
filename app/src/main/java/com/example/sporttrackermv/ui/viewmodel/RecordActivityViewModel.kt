package com.example.sporttrackermv.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.ActivityItem
import com.example.core.model.SaveResult
import com.example.core.model.SaveResultDto
import com.example.domain.repo.LocalActivityRepository
import com.example.domain.repo.RemoteActivityRepository
import com.example.sporttrackermv.utils.networkStatusFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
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
) : ViewModel() {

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

    private val _saveToDbsResult = MutableSharedFlow<SaveResultDto?>()
    val saveToDbsResult = _saveToDbsResult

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
            .catch { }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ActivityUiState()
            )
    val uiCombineState = _uiCombineState

    /************************************ Filter variables ****************************************/
    private val _filter = MutableStateFlow(ActivityFilter.All)
    val filter: StateFlow<ActivityFilter> = _filter

    /************************************ Methods *************************************************/

    /**
     * Sets the current filter determining which type of activities should be displayed.
     * Used in ListActivityScreen.kt
     * @param f The [ActivityFilter] value to apply.
     */
    fun setFilter(f: ActivityFilter) {
        _filter.value = f
    }

    /**
     * Method to save to both databases.
     * @param activity [ActivityItem] data
     */
    fun saveTo(
        activity: ActivityItem
    ) {
        viewModelScope.launch {
            if (activity.savedRemote) {
                runCatching {
                    remoteRepo.put(activity = activity)
                }.onSuccess {
                    _saveToDbsResult.emit(
                        SaveResultDto(
                            result = SaveResult.SUCCESS,
                            error = ""
                        )
                    )
                }
                    .onFailure {
                        _saveToDbsResult.emit(
                            SaveResultDto(
                                result = SaveResult.ERROR,
                                error = "Failed to save to Firebase"
                            )
                        )
                    }
            } else {
                runCatching {
                    localRepo.upsert(activity = activity)
                }.onSuccess {
                    _saveToDbsResult.emit(
                        SaveResultDto(
                            result = SaveResult.SUCCESS,
                            error = ""
                        )
                    )
                }
                    .onFailure {
                        _saveToDbsResult.emit(
                            SaveResultDto(
                                result = SaveResult.ERROR,
                                error = "Failed to save to local DB"
                            )
                        )
                    }
            }
        }
    }

    /**
     * Other methods for work with db's
     * .
     * .
     * .
     * .
     * .
     * .
     */
}
