package org.delcom.pam_2026_ifs23053_proyek1_fe.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel   // ← tambahkan import ini
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.CustomSnackbar
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.HomeScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.ProfileScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs.JobsScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs.JobAddScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs.JobDetailScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs.JobEditScreen
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Ambil ViewModel dengan hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()
    val jobViewModel: JobViewModel = hiltViewModel()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) { snackbarData ->
            CustomSnackbar(snackbarData, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
        } },
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.RouteNames.Home.path,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F8FA))
        ) {
            // Auth Login
            composable(
                route = ConstHelper.RouteNames.AuthLogin.path,
            ) { _ ->
                AuthLoginScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                )
            }

            // Auth Register
            composable(
                route = ConstHelper.RouteNames.AuthRegister.path,
            ) { _ ->
                AuthRegisterScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                )
            }

            // Home
            composable(
                route = ConstHelper.RouteNames.Home.path,
            ) { _ ->
                HomeScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel
                )
            }

            // Profile
            composable(
                route = ConstHelper.RouteNames.Profile.path,
            ) { _ ->
                ProfileScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel
                )
            }

            // Jobs (Daftar Lowongan)
            composable(
                route = ConstHelper.RouteNames.Jobs.path,
            ) { _ ->
                JobsScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel
                )
            }

            // Job Add (Tambah Lowongan)
            composable(
                route = ConstHelper.RouteNames.JobAdd.path,
            ) { _ ->
                JobAddScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel
                )
            }

            // Job Detail
            composable(
                route = ConstHelper.RouteNames.JobDetail.path,
                arguments = listOf(
                    navArgument("jobId") { type = NavType.StringType },
                )
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                JobDetailScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    jobId = jobId
                )
            }

            // Job Edit
            composable(
                route = ConstHelper.RouteNames.JobEdit.path,
                arguments = listOf(
                    navArgument("jobId") { type = NavType.StringType },
                )
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
                JobEditScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    jobId = jobId
                )
            }
        }
    }
}