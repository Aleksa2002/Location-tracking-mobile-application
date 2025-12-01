package com.example.findteacher

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.findteacher.components.BottomBar
import com.example.findteacher.navigation.AppNavigation
import com.example.findteacher.navigation.Screen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FindTeacherApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = Screen.valueOf(
        backStackEntry?.destination?.route
            ?.substringBefore("/")
            ?.substringBefore("?") ?: Screen.LogIn.name
    )
    Scaffold(
        bottomBar = {
            if(currentScreen != Screen.LogIn && currentScreen != Screen.SignUp) {
               BottomBar(
                   currentScreen = currentScreen,
                   navController = navController
               )
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}