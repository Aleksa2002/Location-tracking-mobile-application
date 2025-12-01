package com.example.findteacher.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import com.example.findteacher.R
import com.example.findteacher.models.Teacher
import com.example.findteacher.viewmodels.HomeViewModel
import com.google.android.gms.maps.model.LatLng

@Composable
fun AddTeacherModal(
    modifier: Modifier = Modifier,
    location: LatLng,
    viewModel: HomeViewModel,
    onClose: () -> Unit
) {
    val teacherInfo = remember {
        mutableStateOf(Teacher(age = 30))
    }
    val imageUri = remember { mutableStateOf(Uri.EMPTY) }

    Dialog(onDismissRequest = { onClose() }) {
        Column(
            modifier = Modifier
                .wrapContentSize()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(dimensionResource(id = R.dimen.padding_small))
                )
                .padding(dimensionResource(id = R.dimen.padding_large))
                .verticalScroll(state = rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.add_teacher),
                style = MaterialTheme.typography.headlineMedium
            )
            ImagePicker(selectedImageUri = imageUri)
            InputField(
                value = teacherInfo.value.fullName,
                onValueChange = { teacherInfo.value = teacherInfo.value.copy(fullName = it) },
                label = R.string.full_name,
            )
            InputField(
                value = teacherInfo.value.description,
                onValueChange = { teacherInfo.value = teacherInfo.value.copy(description = it) },
                label = R.string.description,
                singleLine = false,
                painter = painterResource(id = R.drawable.description_icon)
            )
            PlusMinusNumberInput(
                label = R.string.age,
                value = teacherInfo.value.age,
                onIncrement = { teacherInfo.value = teacherInfo.value.copy(age = teacherInfo.value.age + 1) },
                onDecrement = { teacherInfo.value = teacherInfo.value.copy(age = teacherInfo.value.age - 1) }
            )
            DropdownMenu(
                optionsList = listOf(
                    "Mathematics", "Physics", "Chemistry",
                    "Biology", "History", "Geography", "English", "German", "Other"
                ),
                value = teacherInfo.value.subject,
                onValueChange = { teacherInfo.value = teacherInfo.value.copy(subject = it) },
                label = R.string.subject
            )
            InputField(
                value = teacherInfo.value.phoneNumber,
                onValueChange = { teacherInfo.value = teacherInfo.value.copy(phoneNumber = it) },
                keyboardType = KeyboardType.Phone,
                label = R.string.phone_number,
                leadingIcon = Icons.Filled.Phone
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        viewModel.addTeacher(
                            teacherInfo.value.fullName,
                            teacherInfo.value.description,
                            teacherInfo.value.subject,
                            teacherInfo.value.age,
                            imageUri.value,
                            teacherInfo.value.phoneNumber,
                            location
                        )
                        onClose()
                    },
                    enabled = teacherInfo.value.let {
                        it.fullName.isNotBlank() && it.description.isNotBlank()
                                && it.subject.isNotBlank() && it.phoneNumber.isNotBlank()
                                && imageUri != Uri.EMPTY
                    }
                ) {
                    Text(text = stringResource(id = R.string.save))
                }
                Button(onClick = {
                    teacherInfo.value = Teacher()
                    onClose()
                }) {
                    Text(text = stringResource(id = R.string.close))
                }
            }
        }
    }
}