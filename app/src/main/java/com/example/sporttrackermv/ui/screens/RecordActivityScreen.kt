package com.example.sporttrackermv.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.core.model.ActivityItem
import com.example.sporttrackermv.RecordActivityViewModel
import com.example.sporttrackermv.extension.clearFocusOnTap
import com.example.sporttrackermv.ui.components.BaseInputText
import com.example.sporttrackermv.ui.components.BaseSwitchWithTitles

@Composable
fun RecordActivityScreen(
    navController: NavHostController,
    recordViewModel: RecordActivityViewModel = hiltViewModel()
) {
    var activity by rememberSaveable { mutableStateOf("") }
    var place by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var saveToRemote by rememberSaveable { mutableStateOf(false) }

    val isConnected by recordViewModel.isOnline.collectAsStateWithLifecycle(false)
    val roomUi by recordViewModel.uiRoomState.collectAsStateWithLifecycle()
    val firebaseUi by recordViewModel.uiFirebaseState.collectAsStateWithLifecycle()
    val allData by recordViewModel.uiCombineState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize()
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
                }
            ) {
                Text(
                    text = "Save to "
                )
            }
        }
    }
}
