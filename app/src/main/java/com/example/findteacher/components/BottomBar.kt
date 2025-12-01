package com.example.findteacher.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.navigation.NavHostController
import com.example.findteacher.R
import com.example.findteacher.navigation.Screen

@Composable
fun BottomBar(
    modifier: Modifier = Modifier,
    currentScreen: Screen,
    navController: NavHostController
    ) {
    NavigationBar {
        Screen.entries
            .filter { screen: Screen ->
                screen != Screen.LogIn && screen != Screen.SignUp && screen != Screen.Teacher
            }.forEach { screen ->
                NavigationBarItem(
                    selected = currentScreen == screen,
                    onClick = {
                        if (currentScreen != screen)
                            navController.navigate(screen.name)
                    },
                    icon = {
                        Icon(
                            modifier = Modifier.size(dimensionResource(id = R.dimen.icon_small)),
                            imageVector =
                            if (currentScreen == screen)
                                screen.iconSelected!!
                            else
                                screen.iconUnselected!!,
                            contentDescription = "${screen.title} icon"
                        )
                    }
                )
            }

    }
}