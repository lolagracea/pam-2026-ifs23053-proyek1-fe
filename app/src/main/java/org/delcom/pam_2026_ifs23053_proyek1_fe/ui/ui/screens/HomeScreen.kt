package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.StatusCard
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarMenuItem
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobsUIState

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateJob by jobViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }

    var totalJobs by remember { mutableStateOf(0) }
    var activeJobs by remember { mutableStateOf(0) }
    var inactiveJobs by remember { mutableStateOf(0) }

    // Load token from DataStore on first composition
    LaunchedEffect(Unit) {
        Log.d("HomeScreen", "Loading token from preferences")
        authViewModel.loadTokenFromPreferences()
    }

    // Handle auth state changes
    LaunchedEffect(uiStateAuth.auth) {
        Log.d("HomeScreen", "Auth state changed: ${uiStateAuth.auth}")
        when (val state = uiStateAuth.auth) {
            is AuthUIState.Success -> {
                val token = state.data.authToken
                Log.d("HomeScreen", "Token loaded: $token")
                authToken = token
                // Load jobs for statistics
                jobViewModel.getAllJobs(token, "")
                isLoading = false
            }
            is AuthUIState.Error -> {
                Log.e("HomeScreen", "Auth error: ${state.message}")
                // Token not available, redirect to login
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.AuthLogin.path,
                    true
                )
                isLoading = false
            }
            is AuthUIState.Loading -> {
                isLoading = true
            }
        }
    }

    // Update statistics when jobs are loaded
    LaunchedEffect(uiStateJob.jobs) {
        if (uiStateJob.jobs is JobsUIState.Success) {
            val jobs = (uiStateJob.jobs as JobsUIState.Success).data
            totalJobs = jobs.size
            activeJobs = jobs.count { it.isActive }
            inactiveJobs = totalJobs - activeJobs
            Log.d("HomeScreen", "Jobs loaded: total=$totalJobs, active=$activeJobs")
        } else if (uiStateJob.jobs is JobsUIState.Error) {
            Log.e("HomeScreen", "Jobs error: ${(uiStateJob.jobs as JobsUIState.Error).message}")
        }
    }

    // Handle logout: callback version
    fun onLogout(token: String) {
        Log.d("HomeScreen", "Logout called with token: $token")
        authViewModel.logout(token) { success, message ->
            if (success) {
                Log.d("HomeScreen", "Logout success, redirecting to login")
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.AuthLogin.path,
                    true
                )
            } else {
                Log.e("HomeScreen", "Logout error: $message")
                // Optionally show snackbar
            }
        }
    }

    if (isLoading || authToken == null) {
        LoadingUI()
        return
    }

    val menuItems = listOf(
        TopAppBarMenuItem(
            text = "Profile",
            icon = Icons.Filled.Person,
            route = ConstHelper.RouteNames.Profile.path
        ),
        TopAppBarMenuItem(
            text = "Logout",
            icon = Icons.AutoMirrored.Filled.Logout,
            route = null,
            onClick = { onLogout(authToken!!) }
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "JobStreet",
            showBackButton = false,
            customMenuItems = menuItems
        )
        Box(modifier = Modifier.weight(1f)) {
            HomeUI(
                totalJobs = totalJobs,
                activeJobs = activeJobs,
                inactiveJobs = inactiveJobs,
                navController = navController
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeUI(
    totalJobs: Int = 0,
    activeJobs: Int = 0,
    inactiveJobs: Int = 0,
    navController: NavHostController? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Work,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Selamat Datang",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "JobStreet",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Kelola semua lowongan kerja\ndengan mudah dan efisien.",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                if (navController != null) {
                    Button(
                        onClick = {
                            RouteHelper.to(navController, ConstHelper.RouteNames.Jobs.path)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Lihat Lowongan", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Statistics
        Text(
            text = "Ringkasan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusCard(
                title = "Total",
                value = totalJobs.toString(),
                icon = Icons.Filled.Work
            )
            StatusCard(
                title = "Aktif",
                value = activeJobs.toString(),
                icon = Icons.Filled.CheckCircle
            )
            StatusCard(
                title = "Nonaktif",
                value = inactiveJobs.toString(),
                icon = Icons.Filled.Schedule
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recommendation card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(0.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        text = "Rekomendasi untuk Anda",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Temukan lowongan kerja terbaru yang sesuai dengan keahlian Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
