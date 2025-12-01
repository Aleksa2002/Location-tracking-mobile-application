package com.example.findteacher.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.findteacher.R
import com.example.findteacher.models.Teacher
import com.example.findteacher.navigation.Screen

@Composable
fun TeacherCard(
    modifier: Modifier = Modifier,
    teacher: Teacher,
    navController: NavController
) {
    Card(
        modifier = Modifier.wrapContentSize()
            .size(dimensionResource(id = R.dimen.image_medium)),
        onClick = { navController.navigate("${Screen.Teacher.name}/${teacher.id}") },
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(id = R.dimen.elevation_medium)
        ),
        border = BorderStroke(
            dimensionResource(id = R.dimen.border_small),
            MaterialTheme.colorScheme.outline
        )
    ) {
        AsyncImage(
            model = teacher.image,
            contentDescription = "${teacher.fullName} profile image",
            modifier = Modifier
                .clip(RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))),
            contentScale = ContentScale.Crop
        )
    }
}