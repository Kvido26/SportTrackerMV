package com.example.sporttrackermv.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BaseSwitchWithTitles(
    modifier: Modifier,
    titleOff: String,
    titleOn: String,
    onCheckedChange: (Boolean) -> Unit,
    state: Boolean,
    isEnabled: Boolean = true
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
            },
            enabled = isEnabled
        )
        Text(
            text = if (state) titleOn else titleOff,
            overflow = TextOverflow.Ellipsis
        )
    }
}