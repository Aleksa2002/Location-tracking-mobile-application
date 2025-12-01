package com.example.findteacher.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.findteacher.R
import com.example.findteacher.models.Teacher
import com.example.findteacher.navigation.Screen

@Composable
fun TeacherDetailsModal(
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
    teacher: Teacher,
    navController: NavController
) {
    Dialog(onDismissRequest = { onClose() }) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(
                        dimensionResource(id = R.dimen.padding_small)
                    )
                )
                .padding(dimensionResource(id = R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = teacher.image,
                contentDescription = "${teacher.fullName} profile image",
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.image_medium))
                    .padding(dimensionResource(id = R.dimen.padding_small))
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Text(
                text = teacher.fullName,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = teacher.description,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.widthIn(max = 200.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    navController.navigate("${Screen.Teacher.name}/${teacher.id}")
                }) {
                    Text(text = stringResource(id = R.string.details))
                }
                Button(onClick = {
                    onClose()
                }) {
                    Text(text = stringResource(id = R.string.close))
                }
            }
        }
    }
}
