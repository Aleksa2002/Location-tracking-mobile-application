package com.example.findteacher.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.findteacher.R
import com.example.findteacher.models.Rate

@Composable
fun RatingButtons(
    modifier: Modifier = Modifier,
    startIndex: State<Rate?>,
    onClick: (Int) -> Unit
) {

    val selectedIndex = remember {
        mutableStateOf<Int?>(null)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ){
            for (i in 1..5) {
                val rating = if (selectedIndex.value == null)
                    if (startIndex.value == null)
                        3
                    else
                        startIndex.value!!.value
                else
                    selectedIndex.value!!

                val color = if (i <= rating)
                    MaterialTheme.colorScheme.surfaceTint
                else
                    MaterialTheme.colorScheme.outlineVariant

                Icon(
                    modifier = Modifier
                        .size(dimensionResource(id = R.dimen.icon_medium))
                        .clip(CircleShape)
                        .clickable {
                            selectedIndex.value = i
                        }
                    ,
                    imageVector = Icons.Filled.Star,
                    tint = color,
                    contentDescription = ""
                )
            }
        }
        Button(
            onClick = {
                onClick(selectedIndex.value ?: 3)
            },
            enabled =
                if (selectedIndex.value == null)
                    startIndex.value == null
                else if (startIndex.value != null)
                    selectedIndex.value != startIndex.value!!.value
                else
                    true
        ) {
            Text(text = stringResource(id = R.string.rate_teacher))
        }
    }
}