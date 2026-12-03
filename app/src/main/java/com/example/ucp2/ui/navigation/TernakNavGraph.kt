package com.example.ucp2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository
import com.example.ucp2.ui.auth.AuthViewModel
import com.example.ucp2.ui.auth.LoginScreen
import com.example.ucp2.ui.auth.RegisterScreen
import com.example.ucp2.ui.hewan.DetailHewanScreen
import com.example.ucp2.ui.hewan.HewanFormScreen
import com.example.ucp2.ui.hewan.HewanViewModel
import com.example.ucp2.ui.hewan.HomeKatalogScreen

/**
 * Definisi seluruh rute Navigation Compose pada aplikasi TernakKU.
 */
object TernakRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CREATE = "create"
    const val DETAIL = "detail/{hewanId}"
    const val EDIT = "edit/{hewanId}"

    fun detailRoute(id: Int): String = "detail/$id"
    fun editRoute(id: Int): String = "edit/$id"
}

/**
 * Pengatur navigasi utama aplikasi TernakKU (Navigation Compose).
 * Menentukan halaman awal otomatis berdasarkan keberadaan token JWT di SessionManager,
 * serta menangani logout manual maupun auto-redirect ketika token ditolak (HTTP 401/403).
 */
@Composable
fun TernakNavGraph(
    authRepository: AuthRepository,
    hewanRepository: HewanRepository
) {
    val navController = rememberNavController()

    // Satu instance ViewModel per fitur di level NavHost agar state katalog sinkron antar layar
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.factory(authRepository)
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = HewanViewModel.factory(hewanRepository)
    )

    val startDestination = if (authRepository.isLoggedIn()) {
        TernakRoutes.HOME
    } else {
        TernakRoutes.LOGIN
    }

    // Fungsi terpusat untuk mereset sesi lokal dan kembali ke layar Login
    val navigateToLoginReset: () -> Unit = {
        authRepository.logout()
        hewanViewModel.consumeSessionExpired()
        navController.navigate(TernakRoutes.LOGIN) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(TernakRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(TernakRoutes.HOME) {
                        popUpTo(TernakRoutes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(TernakRoutes.REGISTER)
                }
            )
        }

        composable(TernakRoutes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(TernakRoutes.HOME) {
            HomeKatalogScreen(
                username = authRepository.getUsername(),
                viewModel = hewanViewModel,
                onAddClick = {
                    navController.navigate(TernakRoutes.CREATE)
                },
                onHewanClick = { id ->
                    navController.navigate(TernakRoutes.detailRoute(id))
                },
                onLogoutConfirmed = navigateToLoginReset,
                onSessionExpired = navigateToLoginReset
            )
        }

        composable(
            route = TernakRoutes.DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(TernakRoutes.editRoute(id)) },
                onSessionExpired = navigateToLoginReset
            )
        }

        composable(TernakRoutes.CREATE) {
            HewanFormScreen(
                hewanId = null,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = navigateToLoginReset
            )
        }

        composable(
            route = TernakRoutes.EDIT,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            HewanFormScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSessionExpired = navigateToLoginReset
            )
        }
    }
}
