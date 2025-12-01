package com.example.findteacher.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.DropdownMenu
import com.example.findteacher.components.LabelWithText
import com.example.findteacher.components.TeacherRow
import com.example.findteacher.components.UserCard
import com.example.findteacher.models.FilterState
import com.example.findteacher.viewmodels.HomeViewModel

@Composable
fun TableScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val teachers = homeViewModel.teachers.collectAsState()
    val filter = homeViewModel.filtersState.collectAsState()

    LazyColumn{
        item {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(id = R.dimen.padding_medium)),
                text = stringResource(id = R.string.all_teachers),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
        }
        item {
            DropdownMenu(
                optionsList = listOf(
                    "All", "Mathematics", "Physics", "Chemistry",
                    "Biology", "History", "Geography", "English", "German", "Other"
                ),
                value = filter.value.subject,
                onValueChange = { homeViewModel.updateFilterState(filter.value.copy(subject = it)) },
                label = R.string.subject
            )
        }
        items(teachers.value) {teacher ->
            TeacherRow(
                teacher = teacher,
                navController = navController,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small))
            )
        }
        item { 
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_xl)))
        }
    }
}