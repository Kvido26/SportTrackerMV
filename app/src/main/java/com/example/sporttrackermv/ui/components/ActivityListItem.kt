package com.example.sporttrackermv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.ActivityItem

@Composable
fun ActivityListItem(
    item: ActivityItem
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xff00C48C))
            .padding(10.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(0.7f),
                    text = item.activityName,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    modifier = Modifier.padding(end = 10.dp)
                        .clickable(
                            onClick = { expanded = !expanded }
                        ),
                    painter = painterResource(android.R.drawable.arrow_down_float),
                    contentDescription = ""
                )
            }
            if (expanded) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = item.place,
                    fontSize = 16.sp
                )
                Row {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "${item.duration} minutes",
                        fontSize = 16.sp
                    )
                    val savedIn = if (item.savedRemote) "Remote" else "Local"
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Saved in: $savedIn",
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun ActivityListItemPreview() {
    ActivityListItem(
        ActivityItem(
            activityName = "kkt",
            place = "kkt",
            duration = "125"
        )
    )
}
