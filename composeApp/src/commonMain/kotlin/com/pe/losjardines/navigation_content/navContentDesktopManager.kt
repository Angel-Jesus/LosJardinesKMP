package com.pe.losjardines.navigation_content

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pe.losjardines.navigation.items.ItemsNavScreen
import com.pe.losjardines.navigation_content.items.ItemsContentNavScreen
import com.pe.losjardines.navigation_content.ui.NavigationSideBarScreen
import com.pe.losjardines.presentation.content.home.screen.HomeDesktopScreen

fun NavGraphBuilder.navContentDesktopManager(
    onLogout: () -> Unit
){
    composable(route = ItemsNavScreen.ContentNavScreen.route){
        val contentNavController = rememberNavController()

        NavigationSideBarScreen(
            navController = contentNavController,
            onLogout = onLogout,
            content = {
                NavHost(
                    navController = contentNavController,
                    startDestination = ItemsContentNavScreen.DashboardNavScreen.route
                ) {
                    composable(ItemsContentNavScreen.DashboardNavScreen.route){
                        HomeDesktopScreen(
                            title = ItemsContentNavScreen.DashboardNavScreen.title,
                            onCheckIn = { reservation ->

                            }
                        )
                    }

                    composable(ItemsContentNavScreen.ConsultNavScreen.route){

                    }

                    composable(ItemsContentNavScreen.RegistrationNavScreen.route){

                    }

                    composable(ItemsContentNavScreen.ReservationNavScreen.route){

                    }

                    composable(ItemsContentNavScreen.ReservationRegisterNavScreen.route){

                    }

                    composable(ItemsContentNavScreen.RoomStatusNavScreen.route){

                    }
                }
            }
        )
    }
}