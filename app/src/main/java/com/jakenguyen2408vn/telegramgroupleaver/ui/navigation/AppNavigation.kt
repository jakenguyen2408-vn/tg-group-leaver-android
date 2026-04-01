package com.jakenguyen2408vn.telegramgroupleaver.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jakenguyen2408vn.telegramgroupleaver.data.TelegramRepository
import com.jakenguyen2408vn.telegramgroupleaver.ui.screens.*
import com.jakenguyen2408vn.telegramgroupleaver.viewmodel.*

object Routes {
    const val API_SETUP = "api_setup"
    const val LOGIN = "login"
    const val GROUPS = "groups"
    const val LEAVE_PROGRESS = "leave_progress"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.state.collectAsState()

    // Shared repo instance using the tdlib from AuthViewModel
    val repo = remember(authViewModel.tdlib) { TelegramRepository(authViewModel.tdlib) }
    val groupsViewModel = remember { GroupsViewModel(repo) }
    val leaveViewModel = remember { LeaveViewModel(repo) }

    // Determine start destination
    val startDestination = when (authState.screen) {
        AuthScreen.ApiSetup -> Routes.API_SETUP
        AuthScreen.Authorized -> Routes.GROUPS
        else -> Routes.LOGIN
    }

    // React to auth state changes and navigate
    LaunchedEffect(authState.screen) {
        when (authState.screen) {
            AuthScreen.ApiSetup -> navController.navigate(Routes.API_SETUP) {
                popUpTo(0) { inclusive = true }
            }
            AuthScreen.PhoneInput, AuthScreen.CodeInput, AuthScreen.PasswordInput ->
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.API_SETUP) { inclusive = false }
                }
            AuthScreen.Authorized -> navController.navigate(Routes.GROUPS) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.API_SETUP) {
            ApiSetupScreen(viewModel = authViewModel)
        }
        composable(Routes.LOGIN) {
            LoginScreen(viewModel = authViewModel)
        }
        composable(Routes.GROUPS) {
            GroupsScreen(
                viewModel = groupsViewModel,
                onLeaveSelected = {
                    val selected = groupsViewModel.getSelectedGroups()
                    leaveViewModel.startLeaving(selected)
                    navController.navigate(Routes.LEAVE_PROGRESS)
                }
            )
        }
        composable(Routes.LEAVE_PROGRESS) {
            LeaveProgressScreen(
                viewModel = leaveViewModel,
                onDone = {
                    groupsViewModel.clearSelection()
                    groupsViewModel.loadGroups()
                    navController.popBackStack(Routes.GROUPS, inclusive = false)
                }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(viewModel = authViewModel)
        }
    }
}
