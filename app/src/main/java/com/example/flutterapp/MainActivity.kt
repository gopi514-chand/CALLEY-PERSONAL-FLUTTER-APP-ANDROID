package com.example.flutterapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.flutterapp.ui.screens.*
import com.example.flutterapp.ui.theme.FLUTTERAPPTheme
import com.example.flutterapp.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FLUTTERAPPTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalleyAppNav(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CalleyAppNav(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearInfoMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            viewModel.clearErrorMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = rememberDrawerState(
            initialValue = if (uiState.showDrawer) DrawerValue.Open else DrawerValue.Closed
        ),
        gesturesEnabled = uiState.isLoggedIn,
        drawerContent = {
            SideDrawerContent(
                user = uiState.currentUser,
                onNavigateToSettings = {
                    viewModel.toggleDrawer(false)
                    viewModel.toggleSettingsSheet(true)
                },
                onLogoutClick = {
                    viewModel.toggleDrawer(false)
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCloseDrawer = {
                    viewModel.toggleDrawer(false)
                }
            )
        }
    ) {
        NavHost(
            navController = navController,
            startDestination = if (uiState.isLoggedIn) "tutorial" else "language_selection"
        ) {
            // Screen 01: Choose Your Language
            composable("language_selection") {
                LanguageSelectionScreen(
                    currentLanguage = uiState.selectedLanguage,
                    onLanguageSelect = { lang ->
                        viewModel.selectLanguage(lang)
                    },
                    onContinueClick = {
                        navController.navigate("register")
                    }
                )
            }

            // Screen 02: Register / Sign Up
            composable("register") {
                RegisterScreen(
                    onRegisterClick = { username, email, pass, phone ->
                        viewModel.register(username, email, pass, phone) {
                            navController.navigate("whatsapp_otp")
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate("login")
                    },
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage
                )
            }

            // Screen 03: Whatsapp OTP Verification
            composable("whatsapp_otp") {
                WhatsappOtpScreen(
                    phoneNumber = uiState.mobileNumber,
                    onVerifyClick = { otp ->
                        viewModel.verifyOtp(uiState.currentUser?.email ?: "testing@yopmail.com", otp) {
                            navController.navigate("login")
                        }
                    },
                    onResendOtpClick = {
                        viewModel.sendOtp(uiState.currentUser?.email ?: "testing@yopmail.com") {}
                    },
                    isLoading = uiState.isLoading,
                    infoMessage = uiState.infoMessage,
                    errorMessage = uiState.errorMessage
                )
            }

            // Screen 04: Login / Sign In
            composable("login") {
                LoginScreen(
                    onLoginClick = { email, pass ->
                        viewModel.login(email, pass) {
                            navController.navigate("tutorial") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    },
                    onNavigateToOtp = {
                        navController.navigate("whatsapp_otp")
                    },
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage
                )
            }

            // Screen 05: YouTube Tutorial Video Guide (Appears Right After Login!)
            composable("tutorial") {
                TutorialScreen(
                    user = uiState.currentUser,
                    onOpenDrawer = {
                        viewModel.toggleDrawer(true)
                    },
                    onStartCallingClick = {
                        navController.navigate("dashboard")
                    }
                )
            }

            // Screen 06: Dashboard (User Profile & LOAD NUMBER TO CALL Page)
            composable("dashboard") {
                DashboardScreen(
                    user = uiState.currentUser,
                    listSummary = uiState.currentList,
                    listDetails = uiState.listDetails,
                    onNavigateToListAnalytics = {
                        navController.navigate("list_analytics")
                    },
                    onNavigateToListDetails = {
                        navController.navigate("list_details")
                    },
                    onOpenDrawer = {
                        viewModel.toggleDrawer(true)
                    },
                    onOpenSettings = {
                        viewModel.toggleSettingsSheet(true)
                    },
                    onRefresh = {
                        viewModel.loadUserData()
                    },
                    isLoading = uiState.isLoading
                )
            }

            // Screen 08: Test List Pie Chart Analytics Page (Only shown when Test List is tapped)
            composable("list_analytics") {
                AnalyticsScreen(
                    user = uiState.currentUser,
                    listSummary = uiState.currentList,
                    listDetails = uiState.listDetails,
                    onNavigateToListDetails = {
                        navController.navigate("list_details")
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onOpenDrawer = {
                        viewModel.toggleDrawer(true)
                    },
                    onRefresh = {
                        viewModel.loadUserData()
                    }
                )
            }

            // Call List Details Screen (Lead calls list & outcome log dialog)
            composable("list_details") {
                ListDetailsScreen(
                    listDetails = uiState.listDetails,
                    selectedFilter = uiState.selectedFilter,
                    searchQuery = uiState.searchQuery,
                    onFilterSelect = { filter ->
                        viewModel.setFilter(filter)
                    },
                    onSearchChange = { q ->
                        viewModel.setSearchQuery(q)
                    },
                    onItemClick = { item ->
                        viewModel.selectCallItem(item)
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    showFeedbackDialog = uiState.showFeedbackDialog,
                    selectedItem = uiState.selectedCallItem,
                    onDismissDialog = {
                        viewModel.dismissFeedbackDialog()
                    },
                    onSaveFeedback = { item, status, feedback, duration ->
                        viewModel.updateLeadFeedback(item, status, feedback, duration)
                    }
                )
            }
        }

        // Screen 07: Settings Bottom Sheet Modal Overlay
        if (uiState.showSettingsSheet) {
            SettingsSheet(
                user = uiState.currentUser,
                currentList = uiState.currentList,
                selectedLanguage = uiState.selectedLanguage,
                onDismiss = {
                    viewModel.toggleSettingsSheet(false)
                },
                onLanguageClick = {
                    viewModel.toggleSettingsSheet(false)
                    navController.navigate("language_selection")
                },
                onRefreshListClick = {
                    viewModel.loadUserData()
                }
            )
        }
    }
}
