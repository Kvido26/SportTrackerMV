package com.example.sporttrackermv.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.ActivityItem
import com.example.core.model.SaveResult
import com.example.sporttrackermv.ui.viewmodel.ActivityFilter
import com.example.sporttrackermv.ui.viewmodel.RecordActivityViewModel
import com.example.sporttrackermv.extension.clearFocusOnTap
import com.example.sporttrackermv.ui.components.BaseInputText
import com.example.sporttrackermv.ui.components.BaseSwitchWithTitles

/**
 * Screen to record activities do databases.
 *
 * @param recordViewModel [RecordActivityViewModel] instance
 */
@Composable
fun RecordActivityScreen(
    recordViewModel: RecordActivityViewModel = hiltViewModel()
) {
    var activity by rememberSaveable { mutableStateOf("") }
    var place by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var saveToRemote by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val dbSavingResult by recordViewModel.saveToDbsResult.collectAsStateWithLifecycle(null)
    val isConnected by recordViewModel.isOnline.collectAsStateWithLifecycle(false)

    LaunchedEffect(dbSavingResult) {
        dbSavingResult?.let {
            if (it.result == SaveResult.SUCCESS) {
                Toast.makeText(context, "Activity Saved", Toast.LENGTH_SHORT).show()
                //  clean editFields
                activity = ""
                place = ""
                duration = ""
            } else {
                Toast.makeText(context, "Error: ${it.error}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .clearFocusOnTap()
        ) {
            BaseInputText(
                placeholder = "eg. Football with Joe",
                labelText = "Sport activity",
                fillWidth = true,
                onTextChanged = { value ->
                    activity = value.take(50)
                },
                value = activity,
                maxLines = 2
            )

            BaseInputText(
                labelText = "Place of activity",
                placeholder = "eg. Stadium",
                fillWidth = true,
                onTextChanged = { value ->
                    place = value.take(50)
                },
                value = place,
                maxLines = 2
            )

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                BaseInputText(
                    modifier = Modifier.weight(1f),
                    labelText = "Duration (minutes)",
                    placeholder = "eg. 110",
                    onTextChanged = { value ->
                        val onlyNumber = value.filter { it.isDigit() }
                        duration = onlyNumber.take(4)
                    },
                    value = duration,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )

                BaseSwitchWithTitles(
                    modifier = Modifier.weight(1f),
                    state = saveToRemote,
                    onCheckedChange = { state ->
                        saveToRemote = state
                    },
                    titleOn = "Remote",
                    titleOff = "Local",
                    isEnabled = isConnected
                )
            }

            Button(
                onClick = {
                    recordViewModel.saveTo(
                        activity = ActivityItem(
                            activityName = activity,
                            place = place,
                            duration = duration,
                            savedRemote = saveToRemote,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                },
                colors = ButtonColors(
                    containerColor = if (saveToRemote) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.tertiary,
                    disabledContentColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f),
                    disabledContainerColor = (if (saveToRemote) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary).copy(alpha = 0.4f)
                ),
                enabled = (!activity.isBlank() && !duration.isBlank())
            ) {
                val saveTo =
                    if (saveToRemote) ActivityFilter.Remote.title else ActivityFilter.Local.title
                Text(
                    text = "Save to $saveTo"
                )
            }
        }
    }
}
