package com.example.findteacher.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Scoreboard
import androidx.compose.material.icons.outlined.TableRows
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.findteacher.R
import com.example.findteacher.ui.screens.HomeScreen
import com.example.findteacher.ui.screens.LogInScreen
import com.example.findteacher.ui.screens.ProfileScreen
import com.example.findteacher.ui.screens.ScoreboardScreen
import com.example.findteacher.ui.screens.SignUpScreen
import com.example.findteacher.ui.screens.TableScreen
import com.example.findteacher.ui.screens.TeacherScreen
import com.google.firebase.auth.FirebaseAuth

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation(modifier: Modifier = Modifier, navController: NavHostController) {
    val user = FirebaseAuth.getInstance().currentUser
    val start = if (user != null)
        Screen.Home.name
    else
        Screen.LogIn.name

    NavHost(navController = navController, startDestination = start) {
        composable(route = Screen.LogIn.name) {
            LogInScreen(navController = navController)
        }
        composable(route = Screen.SignUp.name) {
            SignUpScreen(navController = navController)
        }
        composable(route = Screen.Home.name) {
            HomeScreen(navController = navController)
        }
        composable(route = Screen.Scoreboard.name) {
            ScoreboardScreen(navController = navController)
        }
        composable(route = Screen.Table.name) {
            TableScreen(navController = navController)
        }
        composable(
            route = Screen.Teacher.name + "/{teacherId}",
            arguments = listOf(navArgument("teacherId") {
                type = NavType.StringType
            })
        ) {
            TeacherScreen()
        }

        composable(
            route = Screen.Profile.name + "?userId={userId}",
            arguments = listOf(navArgument("userId") {
                type = NavType.StringType
                defaultValue = user?.uid ?: ""
            })
        ) {
            ProfileScreen(navController = navController)
        }

    }
}


enum class Screen(
    @StringRes val title: Int,
    val iconSelected: ImageVector? = null,
    val iconUnselected: ImageVector? = null
) {
    LogIn(title = R.string.log_in),
    SignUp(title = R.string.sign_up),
    Home(title = R.string.app_name, iconSelected = Icons.Filled.Home, iconUnselected = Icons.Outlined.Home),
    Scoreboard(title = R.string.scoreboard, iconSelected = Icons.Filled.Scoreboard, iconUnselected = Icons.Outlined.Scoreboard),
    Table(title =  R.string.table, iconSelected = Icons.Filled.TableRows, iconUnselected = Icons.Outlined.TableRows),
    Profile(title = R.string.profile, iconSelected = Icons.Filled.Person, iconUnselected = Icons.Outlined.Person),
    Teacher(title = R.string.teacher_details)
}