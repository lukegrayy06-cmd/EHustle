package com.grayy.ehustle.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.grayy.ehustle.screens.*
import com.grayy.ehustle.viewmodel.AuthViewModel
import com.grayy.ehustle.viewmodel.ProfileViewModel
import com.grayy.ehustle.viewmodel.TransactionViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    transactionViewModel: TransactionViewModel,
    profileViewModel: ProfileViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) Routes.DASHBOARD else Routes.LOGIN
    ) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = transactionViewModel,
                onNavigateToAdd = {
                    navController.navigate(Routes.ADD_TRANSACTION)
                },
                onNavigateToProfile = {
                    navController.navigate(Routes.PROFILE)
                },
                onNavigateToList = {
                    navController.navigate(Routes.TRANSACTION_LIST)
                },
                onNavigateToMpesa = {
                    navController.navigate(Routes.MPESA)
                }
            )
        }

        composable(Routes.MPESA) {
            MpesaScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROFILE) {

            ProfileScreen(
                viewModel = profileViewModel,

                onLogout = {

                    authViewModel.logout()

                    navController.navigate(
                        Routes.LOGIN
                    ) {
                        popUpTo(0)
                    }
                }
            )
        }

        composable(Routes.ADD_TRANSACTION) {
            AddTransactionScreen(
                viewModel = transactionViewModel,
                onTransactionSaved = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.TRANSACTION_LIST) {
            TransactionListScreen(
                viewModel = transactionViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
