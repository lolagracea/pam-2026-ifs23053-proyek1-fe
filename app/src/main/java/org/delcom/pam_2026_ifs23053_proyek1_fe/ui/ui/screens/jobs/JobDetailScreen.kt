package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import kotlinx.datetime.Clock
import org.delcom.pam_2026_ifs23053_proyek1_fe.R
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.ResponseJobData
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomDialog
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomDialogType
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarMenuItem
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.theme.DelcomTheme
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobActionUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobViewModel

@Composable
fun JobDetailScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel,
    jobId: String
) {
    val uiStateJob by jobViewModel.uiState.collectAsState()
    val uiStateAuth by authViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }

    var job by remember { mutableStateOf<ResponseJobData?>(null) }
    val authToken = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        jobViewModel.getJobById(authToken.value!!, jobId)
    }

    LaunchedEffect(uiStateJob.job) {
        if (uiStateJob.job !is JobUIState.Loading) {
            if (uiStateJob.job is JobUIState.Success) {
                job = (uiStateJob.job as JobUIState.Success).data
                isLoading = false
            } else {
                RouteHelper.back(navController)
            }
        }
    }

    fun onDelete() {
        if (authToken.value == null) return
        isLoading = true
        jobViewModel.deleteJob(authToken.value!!, jobId)
    }

    LaunchedEffect(uiStateJob.jobDelete) {
        when (val state = uiStateJob.jobDelete) {
            is JobActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Jobs.path, true)
                isLoading = false
            }
            is JobActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    fun onChangeLogo(context: Context, file: Uri) {
        if (authToken.value == null) return
        isLoading = true
        val filePart = ToolsHelper.uriToMultipart(context, file, "file")
        jobViewModel.putJobLogo(authToken.value!!, jobId, filePart)
    }

    LaunchedEffect(uiStateJob.jobChangeLogo) {
        when (val state = uiStateJob.jobChangeLogo) {
            is JobActionUIState.Success -> {
                job = job?.copy(updatedAt = Clock.System.now().toString())
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                isLoading = false
            }
            is JobActionUIState.Error -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading || job == null) {
        LoadingUI()
        return
    }

    val detailMenuItems = listOf(
        TopAppBarMenuItem(
            text = "Ubah Data",
            icon = Icons.Filled.Edit,
            route = null,
            onClick = {
                RouteHelper.to(navController, ConstHelper.RouteNames.JobEdit.path.replace("{jobId}", job!!.id))
            }
        ),
        TopAppBarMenuItem(
            text = "Hapus Data",
            icon = Icons.Filled.Delete,
            route = null,
            onClick = { isConfirmDelete = true }
        ),
    )

    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = job!!.title,
            showBackButton = true,
            customMenuItems = detailMenuItems
        )
        Box(modifier = Modifier.weight(1f)) {
            JobDetailUI(job = job!!, onChangeLogo = ::onChangeLogo)
            BottomDialog(
                type = BottomDialogType.ERROR,
                show = isConfirmDelete,
                onDismiss = { isConfirmDelete = false },
                title = "Konfirmasi Hapus Data",
                message = "Apakah Anda yakin ingin menghapus lowongan ini?",
                confirmText = "Ya, Hapus",
                onConfirm = { onDelete() },
                cancelText = "Batal",
                destructiveAction = true
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun JobDetailUI(
    job: ResponseJobData,
    onChangeLogo: (context: Context, file: Uri) -> Unit,
) {
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        dataFile = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero header with gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(top = 24.dp, bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Logo clickable area
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = dataFile ?: ToolsHelper.getJobLogo(job.id, job.updatedAt),
                        contentDescription = "Logo Perusahaan",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (dataFile == null) "Ketuk logo untuk mengubah" else "Gambar baru dipilih",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f)
                )

                if (dataFile != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onChangeLogo(context, dataFile!!) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Simpan Logo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Content card (overlapping hero)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-28).dp)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title + status
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (job.isActive) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.errorContainer
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (job.isActive) "● Aktif" else "● Tidak Aktif",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (job.isActive) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onErrorContainer
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(20.dp))

                // Info rows
                JobInfoRow(icon = Icons.Default.Business, label = "Perusahaan", value = job.company)
                Spacer(modifier = Modifier.height(12.dp))
                JobInfoRow(icon = Icons.Default.LocationOn, label = "Lokasi", value = job.location)
                job.salary?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    JobInfoRow(icon = Icons.Default.AttachMoney, label = "Gaji", value = it, valueColor = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Description card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Deskripsi Pekerjaan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = job.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
private fun JobInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewJobDetailUI() {
    DelcomTheme {
        JobDetailUI(
            job = ResponseJobData(
                id = "1",
                userId = "1",
                title = "Software Engineer",
                description = "Develop and maintain software applications.",
                company = "Tech Corp",
                location = "Jakarta",
                salary = "Rp 10jt - 15jt",
                isActive = true,
                logo = null,
                urlLogo = "",
                createdAt = "",
                updatedAt = ""
            ),
            onChangeLogo = { _, _ -> }
        )
    }
}
