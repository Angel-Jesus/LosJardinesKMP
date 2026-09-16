package com.pe.losjardines.navigation_content

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pe.losjardines.components.dialog.ResultActionDialog
import com.pe.losjardines.navigation.items.ItemsNavScreen
import com.pe.losjardines.navigation_content.items.ItemsContentNavScreen
import com.pe.losjardines.navigation_content.ui.NavigationSideBarScreen
import com.pe.losjardines.navigation_content.ui.navigateSideBar
import com.pe.losjardines.presentation.content.consultation.screen.ConsultationDesktopScreen
import com.pe.losjardines.presentation.content.consultation.screen.ConsultationMobileScreen
import com.pe.losjardines.presentation.content.home.contract.HomeEvent
import com.pe.losjardines.presentation.content.home.screen.HomeDesktopScreen
import com.pe.losjardines.presentation.content.registration.screen.RegistrationDesktopScreen
import com.pe.losjardines.presentation.content.reservation.register.screen.ReservationRegisterDesktopScreen
import com.pe.losjardines.presentation.content.reservation.screen.ReservationDesktopScreen
import com.pe.losjardines.presentation.content.room.screen.RoomDesktopScreen

fun NavGraphBuilder.navContentDesktopManager(
    onLogout: () -> Unit
){
    composable(route = ItemsNavScreen.ContentNavScreen.route){
        val contentNavController = rememberNavController()
        var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

        ResultActionDialog(
            modifier = Modifier,
            title = "Cerrar sesión",
            description = "Si cierra sesión tendra que volver a colocar su usuario y contraseña para volver a ingresar, ¿Deseas continuar?",
            primaryButtonText = "Cerrar sesión",
            secondaryButtonText = "Cancelar",
            visibility = showLogoutDialog,
            onPrimaryClick = {
                onLogout()
                showLogoutDialog = false
            },
            onSecondaryClick = {
                showLogoutDialog = false
            },
            onDismiss = {
                showLogoutDialog = false
            }
        )

        NavigationSideBarScreen(
            navController = contentNavController,
            onLogout = { showLogoutDialog = true },
            content = {
                NavHost(
                    navController = contentNavController,
                    startDestination = ItemsContentNavScreen.DashboardNavScreen.route
                ) {
                    composable(ItemsContentNavScreen.DashboardNavScreen.route){
                        HomeDesktopScreen(
                            title = ItemsContentNavScreen.DashboardNavScreen.title,
                            onCheckIn = { reservation ->
                                navigateSideBar(
                                    contentNavController,
                                    ItemsContentNavScreen.RegistrationNavScreen.createRoute(reservation.remoteId)
                                )
                            }
                        )
                    }

                    composable(ItemsContentNavScreen.ConsultNavScreen.route){
                        ConsultationDesktopScreen(title = ItemsContentNavScreen.ConsultNavScreen.title)
                    }

                    composable(
                        route = ItemsContentNavScreen.RegistrationNavScreen.routeWithArgs,
                        arguments = listOf(
                            navArgument(ItemsContentNavScreen.RegistrationNavScreen.ARG_RESERVATION_ID) {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ){ backStackEntry ->
                        val reservationRemoteId = backStackEntry.arguments
                            ?.getString(ItemsContentNavScreen.RegistrationNavScreen.ARG_RESERVATION_ID)

                        RegistrationDesktopScreen(
                            title = ItemsContentNavScreen.RegistrationNavScreen.title,
                            reservationRemoteId = reservationRemoteId,
                            onCompleted = {
                                navigateSideBar(contentNavController, ItemsContentNavScreen.ConsultNavScreen.route)
                            }
                        )

                    }

                    composable(ItemsContentNavScreen.ReservationNavScreen.route){
                        ReservationDesktopScreen(
                            title = ItemsContentNavScreen.ReservationNavScreen.title,
                            onCheckIn = { reservation ->
                                navigateSideBar(
                                    contentNavController,
                                    ItemsContentNavScreen.RegistrationNavScreen.createRoute(reservation.remoteId)
                                )
                            }
                        )
                    }

                    composable(ItemsContentNavScreen.ReservationRegisterNavScreen.route){
                        ReservationRegisterDesktopScreen(title = ItemsContentNavScreen.ReservationRegisterNavScreen.title)
                    }

                    composable(ItemsContentNavScreen.RoomStatusNavScreen.route){
                        RoomDesktopScreen(title = ItemsContentNavScreen.RoomStatusNavScreen.title)
                    }
                }
            }
        )
    }
}