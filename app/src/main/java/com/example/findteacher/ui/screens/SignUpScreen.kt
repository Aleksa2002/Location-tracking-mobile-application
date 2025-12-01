package com.example.findteacher.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.ImagePicker
import com.example.findteacher.navigation.Screen
import com.example.findteacher.components.InputField
import com.example.findteacher.services.auth.AuthState
import com.example.findteacher.viewmodels.AuthViewModel

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    ) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val fullName = remember { mutableStateOf("") }
    val phoneNumber = remember { mutableStateOf("") }

    val profileImage = remember { mutableStateOf(Uri.EMPTY) }

    val authState = authViewModel.authState.collectAsState()
    val context = LocalContext.current

    authState.value.let {
        when (authState.value) {
            is AuthState.Authenticated -> {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.Home.name) {
                        popUpTo(Screen.Home.name) {
                            inclusive = true
                        }
                    }
                }
            }
            is AuthState.Error -> Toast.makeText (
                context,
                (authState.value as AuthState.Error).message,
                Toast.LENGTH_SHORT
            ).show()
            else -> Unit
        }
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = stringResource(id = R.string.sign_up),
            style = MaterialTheme.typography.displaySmall
        )
        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))

        ImagePicker(selectedImageUri = profileImage)

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
        InputField(
            value = email.value,
            onValueChange = {email.value = it},
            keyboardType = KeyboardType.Email,
            label = R.string.email,
            leadingIcon = Icons.Outlined.Email
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_small)))
        InputField(
            value = password.value,
            onValueChange = {password.value = it},
            keyboardType = KeyboardType.Password,
            label = R.string.password,
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
        InputField(
            value = fullName.value,
            onValueChange = {fullName.value = it},
            label = R.string.full_name,
            leadingIcon = Icons.Outlined.Email
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
        InputField(
            value = phoneNumber.value,
            onValueChange = {phoneNumber.value = it},
            keyboardType = KeyboardType.Phone,
            label = R.string.phone_number,
            leadingIcon = Icons.Outlined.Email
        )

        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_medium)))
        Button(
            onClick = {
                authViewModel.signUp(
                    email.value,
                    password.value,
                    fullName.value,
                    phoneNumber.value,
                    profileImage.value
                )
            },
            enabled = authState.value != AuthState.Loading
        ) {
            Text(text = stringResource(id = R.string.sign_up))
        }

        TextButton(onClick = {
            navController.navigate(Screen.LogIn.name)
        }) {
            Text(text = stringResource(id = R.string.have_account))
        }


    }
}