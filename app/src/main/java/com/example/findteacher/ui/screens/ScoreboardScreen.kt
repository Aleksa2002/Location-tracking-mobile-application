package com.example.findteacher.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.findteacher.AppViewModelProvider
import com.example.findteacher.R
import com.example.findteacher.components.TeacherRow
import com.example.findteacher.components.UserCard
import com.example.findteacher.models.User
import com.example.findteacher.repositories.Resource
import com.example.findteacher.viewmodels.ScoreboardViewModel

@Composable
fun ScoreboardScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    scoreboardViewModel: ScoreboardViewModel = viewModel(factory = AppViewModelProvider.Factory)

) {
    val context = LocalContext.current
    val usersResource = scoreboardViewModel.users.collectAsState()

    val users = remember {
        mutableListOf<User>()
    }

    usersResource.value.let {
        when(it) {
            is Resource.Success -> {
                users.clear()
                users.addAll(it.result)
            }
            is Resource.Error -> Toast.makeText (
                context,
                (usersResource.value as Resource.Error).message,
                Toast.LENGTH_SHORT
            ).show()
            else -> Unit
        }
    }

    LazyColumn{
        item {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = dimensionResource(id = R.dimen.padding_medium)),
                text = stringResource(id = R.string.scoreboard),
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
        }
        items(users) {user ->
            UserCard(
                user = user,
                navController = navController,
                modifier = Modifier.padding(dimensionResource(id = R.dimen.padding_small))
            )
        }
        item {
            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.padding_xl)))
        }
    }
}