package com.example.sporttrackermv.ui.components

import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sporttrackermv.ui.viewmodel.ActivityFilter

@Composable
fun FilterBar(
    selected: ActivityFilter,
    onSelect: (ActivityFilter) -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean = true
) {
    val options = ActivityFilter.entries

    SingleChoiceSegmentedButtonRow(modifier) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = selected == option,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                enabled = !(option == ActivityFilter.Remote && !isOnline)
            ) {
                Text(
                    when (option) {
                        ActivityFilter.All -> ActivityFilter.All.title
                        ActivityFilter.Remote -> ActivityFilter.Remote.title
                        ActivityFilter.Local -> ActivityFilter.Local.title
                    }
                )
            }
        }
    }
}
