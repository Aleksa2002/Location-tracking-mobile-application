package com.example.findteacher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.AddTeacherModal
import com.example.findteacher.components.FiltersModal
import com.example.findteacher.components.SearchBar
import com.example.findteacher.components.TeacherDetailsModal
import com.example.findteacher.models.Teacher
import com.example.findteacher.navigation.Screen
import com.example.findteacher.services.location.UserLocation
import com.example.findteacher.viewmodels.HomeViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val teachers = homeViewModel.teachers.collectAsState()
    val searchText = homeViewModel.searchText.collectAsState()
    val searchResults = homeViewModel.searchResult.collectAsState()
    val filtersState = homeViewModel.filtersState.collectAsState()

    val nis = LatLng(43.321445, 21.896104)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(nis, 17f)
    }
    val uiSettings by remember {
        mutableStateOf(MapUiSettings(zoomControlsEnabled = true, compassEnabled = true))
    }
    val properties by remember {
        mutableStateOf(MapProperties(mapType = MapType.NORMAL))
    }
    val userLocation by remember { mutableStateOf(UserLocation.location) }


    if (userLocation.value != null) {
        LaunchedEffect(key1 = true) {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newCameraPosition(
                    CameraPosition(
                        userLocation.value!!, 17f, 0f, 0f
                    )
                ),
                durationMs = 1000
            )
        }
    }

    val showAddTeacherDialog = remember {
        mutableStateOf(false)
    }

    val clickedTeacher = remember {
        mutableStateOf<Teacher?>(null)
    }

    val showFiltersDialog = remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            if (showAddTeacherDialog.value && userLocation.value != null)
                AddTeacherModal(
                    location = userLocation.value!!,
                    viewModel = homeViewModel,
                    onClose = { showAddTeacherDialog.value = false }
                )
            if (clickedTeacher.value != null)
                TeacherDetailsModal(
                    onClose = { clickedTeacher.value = null },
                    teacher = clickedTeacher.value!!,
                    navController = navController
                )
            if (showFiltersDialog.value)
                FiltersModal(
                    onClose = { showFiltersDialog.value = false },
                    filterState = filtersState.value,
                    onApplyFilters = { homeViewModel.updateFilterState(it) },
                    homeViewModel = homeViewModel
                )
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = properties,
                uiSettings = uiSettings

            ) {
                if (userLocation.value != null) {
                    MarkerComposable(
                        title = "Your location",
                        state = MarkerState(
                            position = userLocation.value!!
                        )
                    ) {
                        Icon(
                            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_small)),
                            imageVector = Icons.Filled.Man, contentDescription = "",
                            tint = MaterialTheme.colorScheme.surfaceTint
                        )
                    }
                    teachers.value.forEach { teacher ->
                        Marker(
                            state = MarkerState(
                                position = LatLng(
                                    teacher.location.latitude,
                                    teacher.location.longitude
                                )
                            ),
                            onClick = {
                                clickedTeacher.value = teacher
                                true
                            }
                        )
                    }
                }
            }
            SearchBar(
                modifier = Modifier.align(Alignment.TopCenter),
                searchText = searchText.value,
                onSearchChange = { homeViewModel.updateSearchText(it) },
                onSearchClear = { homeViewModel.updateSearchText("") },
                onResultClick = { navController.navigate("${Screen.Teacher.name}/${it}") },
                teachers = searchResults.value
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = dimensionResource(id = R.dimen.padding_xl))
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        showFiltersDialog.value = true
                    }
                ) {
                    Icon(imageVector = Icons.Filled.Menu, contentDescription = "")
                }
                Button(
                    onClick = {
                        showAddTeacherDialog.value = true
                    }
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "")
                }
            }
        }
    }
}
