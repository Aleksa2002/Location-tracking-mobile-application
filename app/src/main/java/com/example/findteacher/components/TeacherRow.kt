package com.example.findteacher.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.findteacher.R
import com.example.findteacher.models.Teacher
import com.example.findteacher.models.User
import com.example.findteacher.navigation.Screen

@Composable
fun TeacherRow(
    modifier: Modifier = Modifier,
    teacher: Teacher,
    navController: NavController
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.elevation_medium)
        ),
        border = BorderStroke(
            dimensionResource(id = R.dimen.border_small),
            MaterialTheme.colorScheme.outline
        )
    ) {
        Row (
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(id = R.dimen.padding_small)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = teacher.image,
                contentDescription = "${teacher.fullName} profile image",
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.image_small))
                    .padding(dimensionResource(id = R.dimen.padding_small))
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = dimensionResource(id = R.dimen.padding_small)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = dimensionResource(id = R.dimen.padding_small)),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = teacher.fullName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = teacher.subject,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Icon(
                    modifier = Modifier.clickable {
                        navController.navigate("${Screen.Teacher.name}/${teacher.id}")
                    },
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "")
            }
        }
    }

}