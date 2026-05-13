package com.example.acips.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.acips.core.constants.AppRoutes
import com.example.acips.presentation.component.AcipsBottomNavBar
import com.example.acips.presentation.screen.auth.LoginScreen
import com.example.acips.presentation.screen.chatbot.ChatbotScreen
import com.example.acips.presentation.screen.checklist.ChecklistScreen
import com.example.acips.presentation.screen.diagnosis.DiagnosisScreen
import com.example.acips.presentation.screen.diagnosis.ResultsScreen
import com.example.acips.presentation.screen.home.HomeScreen
import com.example.acips.presentation.screen.map.OfficesMapScreen
import com.example.acips.presentation.screen.onboarding.OnboardingScreen
import com.example.acips.presentation.screen.onboarding.SplashScreen
import com.example.acips.presentation.screen.profile.ProfileScreen
import com.example.acips.presentation.screen.programs.ProgramDetailScreen
import com.example.acips.presentation.screen.scanner.ScannerScreen
import com.example.acips.presentation.screen.scanner.ValidationResultScreen
import com.example.acips.presentation.screen.tramite.TramiteTrackingScreen
import com.example.acips.presentation.screen.visit.PrepareVisitScreen
import com.example.acips.presentation.screen.wallet.WalletScreen
import com.example.acips.presentation.viewmodel.AuthState
import com.example.acips.presentation.viewmodel.AuthViewModel
import com.example.acips.presentation.viewmodel.ScannerViewModel
import com.google.firebase.auth.FirebaseAuth

private val bottomBarRoutes = setOf(
    AppRoutes.HOME,
    AppRoutes.RESULTS,
    AppRoutes.PROFILE,
    AppRoutes.WALLET,
    AppRoutes.TRAMITES
)

@Composable
fun AppNavHost(vm: AuthViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = currentRoute in bottomBarRoutes

    val authState by vm.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.LoggedOut -> {
                navController.navigate(AppRoutes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
            else -> {}
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (showBottomBar) {
                AcipsBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { navController.navigate(it) { launchSingleTop = true } },
                    onScanClick = { navController.navigate(AppRoutes.SCANNER) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.SPLASH,
            modifier = Modifier.padding(padding),
            enterTransition  = { slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300)) },
            exitTransition   = { slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(300)) },
            popEnterTransition  = { slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(300)) },
            popExitTransition   = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300)) }
        ) {
            // ── Onboarding ──────────────────────────────────────────────────────
            composable(
                route = AppRoutes.SPLASH,
                enterTransition = { fadeIn(tween(400)) },
                exitTransition  = { fadeOut(tween(400)) }
            ) {
                val isLoggedIn = remember { FirebaseAuth.getInstance().currentUser != null }
                SplashScreen(
                    onNavigate = {
                        val dest = if (isLoggedIn) AppRoutes.HOME else AppRoutes.LOGIN
                        navController.navigate(dest) {
                            popUpTo(AppRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.ONBOARDING) {
                OnboardingScreen(onNavigate = { navController.navigate(it) })
            }

            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    onNavigate = { dest ->
                        navController.navigate(dest) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // ── Main tabs ───────────────────────────────────────────────────────
            composable(AppRoutes.HOME) {
                HomeScreen(onNavigate = { navController.navigate(it) })
            }

            composable(AppRoutes.RESULTS) {
                ResultsScreen(onNavigate = { navController.navigate(it) })
            }

            composable(AppRoutes.PROFILE) {
                ProfileScreen(
                    onLogout = {
                        vm.logout()
                    }
                )
            }

            composable(AppRoutes.WALLET) {
                WalletScreen(onNavigate = { navController.navigate(it) })
            }

            // ── Diagnosis ───────────────────────────────────────────────────────
            composable(AppRoutes.DIAGNOSIS) {
                DiagnosisScreen(onNavigate = { navController.navigate(it) })
            }

            // ── Program detail ──────────────────────────────────────────────────
            composable(
                route = AppRoutes.PROGRAM_DETAIL,
                arguments = listOf(navArgument("programId") { type = NavType.StringType })
            ) { backStack ->
                ProgramDetailScreen(
                    programId = backStack.arguments?.getString("programId") ?: "",
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Scanner ─────────────────────────────────────────────────────────
            composable(
                route = AppRoutes.SCANNER,
                enterTransition = { slideInVertically(tween(350)) { it } + fadeIn(tween(350)) },
                exitTransition  = { slideOutVertically(tween(350)) { it } + fadeOut(tween(350)) }
            ) {
                ScannerScreen(
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(AppRoutes.VALIDATION) {
                val scannerEntry = remember(navController.currentBackStackEntry) {
                    navController.getBackStackEntry(AppRoutes.SCANNER)
                }
                val scannerVm: ScannerViewModel = hiltViewModel(scannerEntry)
                ValidationResultScreen(
                    onNavigate = { navController.navigate(it) },
                    vm = scannerVm
                )
            }

            // ── Checklist ───────────────────────────────────────────────────────
            composable(
                route = AppRoutes.CHECKLIST,
                arguments = listOf(navArgument("programId") { type = NavType.StringType })
            ) { backStack ->
                ChecklistScreen(
                    programId = backStack.arguments?.getString("programId") ?: "",
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Prepare visit ───────────────────────────────────────────────────
            composable(
                route = AppRoutes.PREPARE_VISIT,
                arguments = listOf(navArgument("programId") { type = NavType.StringType })
            ) { backStack ->
                PrepareVisitScreen(
                    programId = backStack.arguments?.getString("programId") ?: "",
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Tramites list ────────────────────────────────────────────────────
            composable(AppRoutes.TRAMITES) {
                TramiteTrackingScreen(
                    tramiteId = null,
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Tramite tracking ────────────────────────────────────────────────
            composable(
                route = AppRoutes.TRAMITE,
                arguments = listOf(navArgument("tramiteId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStack ->
                TramiteTrackingScreen(
                    tramiteId = backStack.arguments?.getString("tramiteId"),
                    onNavigate = { navController.navigate(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Chatbot ─────────────────────────────────────────────────────────
            composable(
                route = AppRoutes.CHATBOT,
                enterTransition = { slideInVertically(tween(350)) { it } + fadeIn(tween(350)) },
                exitTransition  = { slideOutVertically(tween(350)) { it } + fadeOut(tween(350)) }
            ) {
                ChatbotScreen(onBack = { navController.popBackStack() })
            }

            // ── Map ─────────────────────────────────────────────────────────────
            composable(AppRoutes.MAP) {
                OfficesMapScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
