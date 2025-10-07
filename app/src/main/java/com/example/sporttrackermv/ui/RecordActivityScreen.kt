package com.example.sporttrackermv.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController

@Composable
fun RecordActivityScreen(
    navController: NavHostController
) {

    var kkt1 by rememberSaveable { mutableStateOf("") }
    println(navController)

    Column(
        modifier = Modifier.padding(20.dp)
    ) {

        BaseInputText(
            placeholder = "eg. Football with Joe",
            labelText = "Sport activity",
            fillWidth = true,
            onTextChanged = { value ->
                kkt1 = value
            },
            value = kkt1
        )

        BaseInputText(
            labelText = "Place of activity",
            placeholder = "eg. Stadium",
            fillWidth = true,
            onTextChanged = {},
            value = ""
        )

        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            BaseInputText(
                modifier = Modifier.weight(1f),
                labelText = "Duration (minutes)",
                placeholder = "eg. 110",
                onTextChanged = {},
                value = ""
            )

            Switch(
                modifier = Modifier.weight(1f),
                checked = false,
                onCheckedChange = {}
            )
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
    value: String
) {
    //var text by rememberSaveable { mutableStateOf("") }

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
