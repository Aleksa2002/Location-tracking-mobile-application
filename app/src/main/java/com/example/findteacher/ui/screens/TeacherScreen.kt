package com.example.findteacher.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.LabelWithText
import com.example.findteacher.components.RatingButtons
import com.example.findteacher.models.Teacher
import com.example.findteacher.repositories.Resource
import com.example.findteacher.viewmodels.TeacherViewModel

@Composable
fun TeacherScreen(
    modifier: Modifier = Modifier,
    teacherViewModel: TeacherViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val teacherResource = teacherViewModel.teacher.collectAsState()
    val avgRate = teacherViewModel.avgRange.collectAsState()
    val userRate = teacherViewModel.userRate.collectAsState()
    val context = LocalContext.current

    val teacher = remember {
        mutableStateOf<Teacher?>(null)
    }

    teacherResource.value.let {
        when(it) {
            is Resource.Success -> {
                teacher.value = it.result
            }
            is Resource.Error -> Toast.makeText (
                context,
                (teacherResource.value as Resource.Error).message,
                Toast.LENGTH_SHORT
            ).show()
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
    ) {
        if(teacher.value != null) {
            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = stringResource(id = R.string.teacher_details),
                style = MaterialTheme.typography.headlineLarge,
            )
            AsyncImage(
                model = teacher.value!!.image,
                contentDescription = "",
                modifier = Modifier
                    .size(dimensionResource(id = R.dimen.image_large))
                    .border(
                        BorderStroke(
                            dimensionResource(id = R.dimen.border_medium),
                            MaterialTheme.colorScheme.outlineVariant
                        ),
                        CircleShape
                    )
                    .clip(CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            LabelWithText(label = R.string.full_name, text = teacher.value!!.fullName)
            LabelWithText(label = R.string.description, text = teacher.value!!.description)
            LabelWithText(label = R.string.subject, text = teacher.value!!.subject)
            LabelWithText(label = R.string.age, text = teacher.value!!.age.toString())
            LabelWithText(label = R.string.phone_number, text = teacher.value!!.phoneNumber)
            LabelWithText(label = R.string.average_rate, text = avgRate.value.toString())

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
            RatingButtons(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                startIndex = userRate,
                onClick = {
                    if (userRate.value == null)
                        teacherViewModel.addRate(it)
                    else
                        teacherViewModel.updateRate(it, userRate.value!!.id)
                }
            )
        }
    }
}