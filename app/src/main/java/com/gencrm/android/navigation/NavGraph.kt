package com.gencrm.android.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gencrm.android.ui.auth.SignInScreen
import com.gencrm.android.ui.components.MainShell
import com.gencrm.android.ui.home.HomeScreen
import com.gencrm.android.ui.home.ReportsScreen
import com.gencrm.android.ui.home.SettingsScreen
import com.gencrm.android.ui.accounts.AccountsScreen
import com.gencrm.android.ui.customers.ClientsScreen
import com.gencrm.android.ui.deals.DealsScreen
import com.gencrm.android.ui.tasks.TasksScreen
import com.gencrm.android.ui.inbox.InboxScreen
import com.gencrm.android.ui.inbox.ConversationDetailScreen
import com.gencrm.android.ui.viewmodel.AuthViewModel

sealed class Screen(val route: String) {
    object SignIn : Screen("sign_in")
    object Home : Screen("home")
    object Accounts : Screen("accounts")
    object Clients : Screen("clients")
    object Inbox : Screen("inbox")
    object Deals : Screen("deals")
    object Tasks : Screen("tasks")
    object Reports : Screen("reports")
    object Settings : Screen("settings")
    object ConversationDetail : Screen("conversation_detail/{conversationId}") {
        fun createRoute(conversationId: String) = "conversation_detail/$conversationId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.SignIn.route,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.SignIn.route) {
            SignInScreen(
                onSignInSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                },
                viewModel = authViewModel
            )
        }
        
        composable(Screen.Home.route) {
            MainShell(
                title = "Home",
                navController = navController,
                currentRoute = Screen.Home.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                HomeScreen()
            }
        }
        
        composable(Screen.Accounts.route) {
            MainShell(
                title = "Accounts",
                navController = navController,
                currentRoute = Screen.Accounts.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                AccountsScreen(
                    onNavigateToInbox = { accountId ->
                        navController.navigate(Screen.Inbox.route)
                    }
                )
            }
        }
        
        composable(Screen.Clients.route) {
            MainShell(
                title = "Clients",
                navController = navController,
                currentRoute = Screen.Clients.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                ClientsScreen(
                    onNavigateToInbox = { clientId ->
                        navController.navigate(Screen.Inbox.route)
                    }
                )
            }
        }
        
        composable(Screen.Inbox.route) {
            MainShell(
                title = "Inbox",
                navController = navController,
                currentRoute = Screen.Inbox.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                InboxScreen(
                    navController = navController
                )
            }
        }
        
        composable(Screen.ConversationDetail.route) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId") ?: return@composable
            ConversationDetailScreen(
                conversationId = conversationId,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Deals.route) {
            MainShell(
                title = "Deals",
                navController = navController,
                currentRoute = Screen.Deals.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                DealsScreen()
            }
        }
        
        composable(Screen.Tasks.route) {
            MainShell(
                title = "Tasks",
                navController = navController,
                currentRoute = Screen.Tasks.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                TasksScreen()
            }
        }
        
        composable(Screen.Reports.route) {
            MainShell(
                title = "Reports",
                navController = navController,
                currentRoute = Screen.Reports.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                ReportsScreen()
            }
        }
        
        composable(Screen.Settings.route) {
            MainShell(
                title = "Settings",
                navController = navController,
                currentRoute = Screen.Settings.route,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                    onLogout()
                }
            ) { paddingValues ->
                SettingsScreen()
            }
        }
    }
}
