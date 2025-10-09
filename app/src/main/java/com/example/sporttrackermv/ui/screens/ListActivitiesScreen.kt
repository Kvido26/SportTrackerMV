package com.example.sporttrackermv.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sporttrackermv.ui.viewmodel.ActivityFilter
import com.example.sporttrackermv.ui.viewmodel.RecordActivityViewModel
import com.example.sporttrackermv.ui.components.ActivityListItem
import com.example.sporttrackermv.ui.components.FilterBar

/**
 * Screen for list of saved Activities.
 *
 * @param recordViewModel [RecordActivityViewModel] instance
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListActivitiesScreen(
    recordViewModel: RecordActivityViewModel
) {
    val isConnected by recordViewModel.isOnline.collectAsStateWithLifecycle(false)
    val roomUi by recordViewModel.uiRoomState.collectAsStateWithLifecycle()
    val firebaseUi by recordViewModel.uiFirebaseState.collectAsStateWithLifecycle()
    val allData by recordViewModel.uiCombineState.collectAsStateWithLifecycle()
    val filter by recordViewModel.filter.collectAsStateWithLifecycle()
    var currentUsedData = when (filter) {
        ActivityFilter.All -> { allData }
        ActivityFilter.Local -> { roomUi }
        ActivityFilter.Remote -> { firebaseUi }
    }

    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        stickyHeader {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                FilterBar(
                    selected = filter,
                    onSelect = recordViewModel::setFilter,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    isOnline = isConnected
                )
            }
        }
        items(count = currentUsedData.items.size) { index ->
            ActivityListItem(currentUsedData.items[index])
        }
    }
}
