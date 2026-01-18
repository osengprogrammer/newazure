package com.example.crashcourse.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.navigation.NavGraph.Companion.findStartDestination

import com.example.crashcourse.navigation.Screen
import com.example.crashcourse.ui.add.AddUserScreen
import com.example.crashcourse.ui.add.BulkRegistrationScreen
import com.example.crashcourse.ui.edit.EditUserScreen
import com.example.crashcourse.ui.checkin.CheckInScreen
import com.example.crashcourse.ui.checkin.CheckInRecordScreen
import com.example.crashcourse.viewmodel.FaceIdentityViewModel
import com.example.crashcourse.viewmodel.FaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {

    val navController = rememberNavController()
    var useBackCamera by remember { mutableStateOf(false) }

    // ✅ TWO VIEWMODELS — EACH WITH CLEAR RESPONSIBILITY
    val faceViewModel: FaceViewModel = viewModel()               // list / manage / read-only
    val faceIdentityViewModel: FaceIdentityViewModel = viewModel() // add / edit / delete

    Scaffold(
        bottomBar = { BottomNav(navController) }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Screen.RegistrationMenu.route,
            modifier = Modifier.padding(paddingValues)
        ) {

            /* ───────── CHECK-IN ───────── */

            composable(Screen.CheckIn.route) {
                CheckInScreen(useBackCameraDefault = true)
            }

            composable(Screen.CheckInRecord.route) {
                CheckInRecordScreen()
            }

            /* ───────── REGISTRATION ───────── */

            composable(Screen.RegistrationMenu.route) {
                RegistrationMenuScreen(
                    onNavigateToBulkRegister = {
                        navController.navigate(Screen.BulkRegister.route)
                    },
                    onNavigateToAddUser = {
                        navController.navigate(Screen.AddUser.route)
                    }
                )
            }

            composable(Screen.AddUser.route) {
                AddUserScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onUserAdded = { /* optional refresh */ },
                    viewModel = faceIdentityViewModel
                )
            }

            composable(Screen.BulkRegister.route) {
                BulkRegistrationScreen(
                    faceViewModel = faceViewModel   // ✅ CORRECT
                )
            }

            /* ───────── MANAGE USERS ───────── */

            composable(Screen.Manage.route) {
                FaceListScreen(
                    viewModel = faceViewModel,
                    onEditUser = { user ->
                        navController.navigate(
                            Screen.EditUser.createRoute(user.studentId)
                        )
                    }
                )
            }

            composable(Screen.EditUser.route) { backStackEntry ->
                val studentId =
                    backStackEntry.arguments?.getString("studentId") ?: ""

              EditUserScreen(
    studentId = studentId,
    useBackCamera = useBackCamera,
    onNavigateBack = { navController.popBackStack() },
    onUserUpdated = { /* optional refresh */ },
    faceIdentityViewModel = faceIdentityViewModel,
    faceViewModel = faceViewModel
)

            }

            /* ───────── OPTIONS / ADMIN ───────── */

            composable(Screen.Options.route) {
                OptionsManagementScreen(
                    onNavigateToForm = { type ->
                        navController.navigate(
                            Screen.OptionForm.createRoute(type)
                        )
                    }
                )
            }

            composable(
                route = Screen.OptionForm.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: return@composable
                OptionFormScreen(
                    type = type,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            /* ───────── DEBUG ───────── */

            composable(Screen.Debug.route) {
                DebugScreen(viewModel = faceViewModel)
            }
        }
    }
}

/* ───────────────────────────────────────────── */

@Composable
fun BottomNav(navController: NavHostController) {

    val items = listOf(
        Screen.CheckIn to "Check In",
        Screen.RegistrationMenu to "Register",
        Screen.CheckInRecord to "History",
        Screen.Manage to "Manage",
        Screen.Options to "Options"
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        items.forEach { (screen, label) ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = when (screen) {
                            Screen.CheckIn -> Icons.Default.Person
                            Screen.RegistrationMenu -> Icons.Default.PersonAdd
                            Screen.Manage -> Icons.AutoMirrored.Filled.List
                            Screen.Options -> Icons.Default.Settings
                            Screen.CheckInRecord -> Icons.Default.History
                            Screen.Debug -> Icons.Default.BugReport
                            else -> Icons.Default.Person
                        },
                        contentDescription = label
                    )
                },
                label = { Text(label) }
            )
        }
    }
}
