package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23053_proyek1_fe.R
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.*
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.ResponseJobData
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.*

@Composable
fun JobsScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateJob by jobViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var showFilterDialog by remember { mutableStateOf(false) }
    var filterIsActive by remember { mutableStateOf<Boolean?>(null) }
    var filterLocation by remember { mutableStateOf("") }
    var filterCompany by remember { mutableStateOf("") }

    var jobs by remember { mutableStateOf<List<ResponseJobData>>(emptyList()) }
    var authToken by remember { mutableStateOf<String?>(null) }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    fun fetchJobs(reset: Boolean = true) {
        if (authToken == null) return
        isLoading = reset
        jobViewModel.getAllJobs(
            authToken = authToken!!,
            search = searchQuery.text,
            isActive = filterIsActive,
            location = filterLocation.ifBlank { null },
            company = filterCompany.ifBlank { null },
            reset = reset
        )
    }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        fetchJobs()
    }

    LaunchedEffect(uiStateJob.jobs) {
        if (uiStateJob.jobs !is JobsUIState.Loading) {
            isLoading = false
            if (uiStateJob.jobs is JobsUIState.Success) {
                jobs = (uiStateJob.jobs as JobsUIState.Success).data
            } else if (uiStateJob.jobs is JobsUIState.Error) {
                Log.e("JobsScreen", "Error: ${(uiStateJob.jobs as JobsUIState.Error).message}")
            }
        }
    }

    LaunchedEffect(lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index) {
        if (uiStateJob.jobs is JobsUIState.Success) {
            val state = uiStateJob.jobs as JobsUIState.Success
            if (state.hasMore && !isLoading && jobs.isNotEmpty()) {
                val lastVisibleIndex = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                if (lastVisibleIndex >= jobs.size - 3) {
                    jobViewModel.loadMoreJobs(
                        authToken = authToken!!,
                        search = searchQuery.text,
                        isActive = filterIsActive,
                        location = filterLocation.ifBlank { null },
                        company = filterCompany.ifBlank { null }
                    )
                }
            }
        }
    }

    fun onLogout(token: String) {
        isLoading = true
        authViewModel.logout(token) { success, message ->
            if (success) {
                Log.d("JobsScreen", "Logout success, redirecting to login")
                RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            } else {
                Log.e("JobsScreen", "Logout error: $message")
                coroutineScope.launch { }
                isLoading = false
            }
        }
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
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "Jobs",
            showBackButton = false,
            customMenuItems = menuItems,
            withSearch = true,
            searchQuery = searchQuery,
            onSearchQueryChange = { query -> searchQuery = query },
            onSearchAction = { fetchJobs() }
        )

        // Filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = filterIsActive != null,
                label = if (filterIsActive == true) "Aktif" else if (filterIsActive == false) "Nonaktif" else "Status",
                onClick = { showFilterDialog = true }
            )
            if (filterLocation.isNotBlank()) {
                FilterChip(
                    selected = true,
                    label = filterLocation,
                    onClick = { filterLocation = ""; fetchJobs() },
                    onClear = { filterLocation = ""; fetchJobs() }
                )
            }
            if (filterCompany.isNotBlank()) {
                FilterChip(
                    selected = true,
                    label = filterCompany,
                    onClick = { filterCompany = ""; fetchJobs() },
                    onClear = { filterCompany = ""; fetchJobs() }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            JobsUI(
                jobs = jobs,
                onOpen = { jobId ->
                    RouteHelper.to(
                        navController,
                        ConstHelper.RouteNames.JobDetail.path.replace("{jobId}", jobId)
                    )
                },
                lazyListState = lazyListState
            )

            FloatingActionButton(
                onClick = {
                    RouteHelper.to(navController, ConstHelper.RouteNames.JobAdd.path)
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Lowongan")
            }
        }
        BottomNavComponent(navController = navController)
    }

    if (showFilterDialog) {
        AlertDialog(
            onDismissRequest = { showFilterDialog = false },
            title = {
                Text(
                    "Filter Lowongan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Status",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterOptionButton(label = "Semua", selected = filterIsActive == null, onClick = { filterIsActive = null })
                        FilterOptionButton(label = "Aktif", selected = filterIsActive == true, onClick = { filterIsActive = true })
                        FilterOptionButton(label = "Nonaktif", selected = filterIsActive == false, onClick = { filterIsActive = false })
                    }
                    OutlinedTextField(
                        value = filterLocation,
                        onValueChange = { filterLocation = it },
                        label = { Text("Lokasi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = filterCompany,
                        onValueChange = { filterCompany = it },
                        label = { Text("Perusahaan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFilterDialog = false; fetchJobs() },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Terapkan", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFilterDialog = false }) {
                    Text("Batal")
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun FilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null
) {
    AssistChip(
        onClick = onClick,
        label = {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        leadingIcon = if (selected && onClear != null) {
            {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onClear() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear",
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        } else null,
        shape = RoundedCornerShape(50),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
            labelColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    )
}

@Composable
fun RowScope.FilterOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.weight(1f).height(40.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun JobsUI(
    jobs: List<ResponseJobData>,
    onOpen: (String) -> Unit,
    lazyListState: androidx.compose.foundation.lazy.LazyListState
) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(jobs) { job ->
            JobItemUI(job, onOpen)
        }
        if (jobs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Work,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tidak ada lowongan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Coba ubah filter atau tambah lowongan baru",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun JobItemUI(
    job: ResponseJobData,
    onOpen: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(job.id) },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = ToolsHelper.getJobLogo(job.id, job.updatedAt),
                    contentDescription = job.title,
                    placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = job.company,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = job.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                job.salary?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Status badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (job.isActive) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (job.isActive) "Aktif" else "Nonaktif",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (job.isActive) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
