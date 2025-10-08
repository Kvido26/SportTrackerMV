package com.example.sporttrackermv.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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
import androidx.navigation.NavHostController
import com.example.sporttrackermv.RecordActivityViewModel
import com.example.sporttrackermv.extension.clearFocusOnTap

@Composable
fun RecordActivityScreen(
    navController: NavHostController,
    recordViewModel: RecordActivityViewModel = hiltViewModel()
) {

    var activity by rememberSaveable { mutableStateOf("") }
    var place by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var saveTo by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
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
                    state = saveTo,
                    onCheckedChange = { state ->
                        saveTo = state
                    },
                    titleOn = "On",
                    titleOff = "Off"
                )
            }

            Button(
                onClick = {
                    recordViewModel.upsertActivityItem(
                        activityName = activity,
                        place = place,
                        duration = duration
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

@Composable
fun BaseInputText(
    modifier: Modifier = Modifier,
    placeholder: String,
    labelText: String,
    fillWidth: Boolean = false,
    onTextChanged: (String) -> Unit,
    value: String,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLines: Int = 1
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = labelText,
            fontSize = 14.sp,
            color = Color.Gray
        )

        val modif = if (fillWidth) Modifier.fillMaxWidth() else Modifier
        BasicTextField(
            modifier = modif,
            value = value,
            onValueChange = {
                onTextChanged(it)
            },
            textStyle = TextStyle(
                color = Color.Black,
                fontSize = 16.sp
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            maxLines = maxLines,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Color.Gray
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
fun BaseSwitchWithTitles(
    modifier: Modifier,
    titleOff: String,
    titleOn: String,
    onCheckedChange: (Boolean) -> Unit,
    state: Boolean
) {

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Switch(
            checked = state,
            onCheckedChange = { b ->
                onCheckedChange(b)
            }
        )
        Text(
            text = if (state) titleOn else titleOff,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
fun BaseInputTextPreview() {
    BaseInputText(
        placeholder = "kkt",
        labelText = "kokotek",
        onTextChanged = {},
        value = ""
    )
}
