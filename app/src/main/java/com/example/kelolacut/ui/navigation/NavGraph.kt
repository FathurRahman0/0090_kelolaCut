package com.example.kelolacut.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kelolacut.KelolaCutApp
import com.example.kelolacut.R
import com.example.kelolacut.ui.components.MainScaffold
import com.example.kelolacut.ui.screens.auth.login.LoginScreen
import com.example.kelolacut.ui.screens.auth.register.RegisterScreen
import com.example.kelolacut.ui.screens.welcome.WelcomeScreen

// Navigasi utama aplikasi. Rute fitur ada di financeGraph (Dashboard, keuangan, inventaris, laporan)
// dan barberGraph (Karyawan). Di sini hanya Welcome, Login, Register, dan pengecekan sesi.
@Composable
fun KelolaCutNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route
) {
    val context = LocalContext.current
    val container = (context.applicationContext as KelolaCutApp).container

    // Jika token tersimpan (sudah pernah login), langsung ke Dashboard
    val resolvedStart by produceState<String?>(initialValue = null) {
        value = if (container.authRepository.hasSession()) {
            Screen.Dashboard.route
        } else {
            startDestination
        }
    }

    val start = resolvedStart
    if (start != null) {

        // Sesi berakhir (Refresh Token ditolak): kembali ke Login
        LaunchedEffect(Unit) {
            container.authRepository.sessionExpired.collect {
                Toast.makeText(context, context.getString(R.string.session_expired), Toast.LENGTH_LONG).show()
                navController.navigate(Screen.Login.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }

        MainScaffold(navController = navController) { modifier ->
            NavHost(
                navController = navController,
                startDestination = start,
                modifier = modifier
            ) {

                // WELCOME
                composable(Screen.Welcome.route) {
                    WelcomeScreen(
                        onStartClick = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // LOGIN
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginClick = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onRegisterClick = { navController.navigate(Screen.Register.route) }
                    )
                }

                // REGISTER
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = { navController.popBackStack() },
                        onLoginClick = { navController.popBackStack() }
                    )
                }

                financeGraph(navController)
                barberGraph(navController)
            }
        }
    }
}
