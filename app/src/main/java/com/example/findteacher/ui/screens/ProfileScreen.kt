package com.example.findteacher.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.LabelWithText
import com.example.findteacher.components.TeacherCard
import com.example.findteacher.models.Teacher
import com.example.findteacher.models.User
import com.example.findteacher.navigation.Screen
import com.example.findteacher.repositories.Resource
import com.example.findteacher.services.auth.AuthState
import com.example.findteacher.services.location.LocationService
import com.example.findteacher.viewmodels.AuthViewModel
import com.example.findteacher.viewmodels.ProfileViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val userResource = profileViewModel.user.collectAsState()
    val teachersResource = profileViewModel.teachers.collectAsState()
    val authState = authViewModel.authState.collectAsState()
    authState.value.let {
        when (authState.value) {
            is AuthState.UnAuthenticated -> {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.LogIn.name) {
                        popUpTo(Screen.LogIn.name) {
                            inclusive = true
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val isTrackingServiceEnabled = sharedPreferences.getBoolean("tracking_location", false)

    val checked = remember {
        mutableStateOf(isTrackingServiceEnabled)
    }

    val teachers = remember {
        mutableListOf<Teacher>()
    }

    teachersResource.value.let {
        when(it) {
            is Resource.Success -> {
                teachers.clear()
                teachers.addAll(it.result)
            }
            is Resource.Error -> Toast.makeText (
                context,
                (teachersResource.value as Resource.Error).message,
                Toast.LENGTH_SHORT
            ).show()
            else -> Unit
        }
    }


    val user = remember {
        mutableStateOf<User?>(null)
    }

    userResource.value.let {
        when(it) {
            is Resource.Success -> {
                user.value = it.result
            }
            is Resource.Error -> Toast.makeText (
                context,
                (userResource.value as Resource.Error).message,
                Toast.LENGTH_SHORT
            ).show()
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dimensionResource(id = R.dimen.padding_medium))
            .padding(bottom = dimensionResource(id = R.dimen.padding_xl))
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
    ) {
        if(user.value != null) {
            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = stringResource(id = R.string.profile_details),
                style = MaterialTheme.typography.headlineLarge,
            )
            AsyncImage(
                model = user.value!!.profileImage,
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

            LabelWithText(label = R.string.full_name, text = user.value!!.fullName)
            LabelWithText(label = R.string.email, text = user.value!!.email)
            LabelWithText(label = R.string.phone_number, text = user.value!!.phoneNumber)
            LabelWithText(label = R.string.points, text = user.value!!.points.toString())

            LabelWithText(label = R.string.added_teachers, text = "")

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))

            if (teachers.isEmpty()) {
                Text(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = stringResource(id = R.string.no_teachers)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
                ) {
                    items(teachers) {teacher ->
                        TeacherCard(
                            teacher = teacher,
                            navController = navController
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))



            if (profileViewModel.isMyProfile()) {
                HorizontalDivider()
                Text(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    text = stringResource(id = R.string.settings),
                    style = MaterialTheme.typography.titleLarge
                )
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(id = R.string.notifications)}:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Switch(
                        checked = checked.value,
                        onCheckedChange = {
                            checked.value = it
                            if (it){
                                Intent(context, LocationService::class.java).apply {
                                    action = LocationService.ACTION_STOP
                                    context.stopService(this)
                                }
                                Intent(context, LocationService::class.java).apply {
                                    action = LocationService.ACTION_FIND_NEARBY
                                    context.startForegroundService(this)
                                }
                                with(sharedPreferences.edit()) {
                                    putBoolean("tracking_location", true)
                                    apply()
                                }
                            }else{
                                Intent(context, LocationService::class.java).apply {
                                    action = LocationService.ACTION_STOP
                                    context.stopService(this)
                                }
                                Intent(context, LocationService::class.java).apply {
                                    action = LocationService.ACTION_START
                                    context.startForegroundService(this)
                                }
                                with(sharedPreferences.edit()) {
                                    putBoolean("tracking_location", false)
                                    apply()
                                }
                            }
                        },
                        thumbContent = if (checked.value) {
                            {
                                Icon(imageVector = Icons.Filled.Check, contentDescription = "")
                            }
                        } else
                            null
                    )
                }
                Button(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = { authViewModel.signOut() },
                    enabled = authState.value != AuthState.Loading
                ) {
                    Text(text = stringResource(id = R.string.sign_out))
                }
            }

        }
    }
}
