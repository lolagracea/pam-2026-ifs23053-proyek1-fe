package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.AlertHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.AlertState
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.AlertType
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.ResponseJobData
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.theme.DelcomTheme
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobActionUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobViewModel

@Composable
fun JobEditScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel,
    jobId: String
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateJob by jobViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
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
                isLoading = false
            }
        }
    }

    fun onSave(
        title: String,
        description: String,
        company: String,
        location: String,
        salary: String?,
        isActive: Boolean
    ) {
        isLoading = true
        jobViewModel.putJob(
            authToken = authToken.value!!,
            jobId = jobId,
            title = title,
            description = description,
            company = company,
            location = location,
            salary = salary,
            isActive = isActive
        )
    }

    LaunchedEffect(uiStateJob.jobChange) {
        when (val state = uiStateJob.jobChange) {
            is JobActionUIState.Success -> {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, state.message)
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.JobDetail.path.replace("{jobId}", jobId),
                    popUpTo = ConstHelper.RouteNames.JobDetail.path.replace("{jobId}", jobId),
                    removeBackStack = true
                )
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

    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "Ubah Lowongan",
            showBackButton = true,
        )
        Box(modifier = Modifier.weight(1f)) {
            JobEditUI(job = job!!, onSave = ::onSave)
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun JobEditUI(
    job: ResponseJobData,
    onSave: (
        title: String,
        description: String,
        company: String,
        location: String,
        salary: String?,
        isActive: Boolean
    ) -> Unit
) {
    val alertState = remember { mutableStateOf(AlertState()) }

    var title by remember { mutableStateOf(job.title) }
    var description by remember { mutableStateOf(job.description) }
    var company by remember { mutableStateOf(job.company) }
    var location by remember { mutableStateOf(job.location) }
    var salary by remember { mutableStateOf(job.salary ?: "") }
    var isActive by remember { mutableStateOf(job.isActive) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Edit Informasi",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(0.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                EditFormField(label = "Judul Lowongan") {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        placeholder = { Text("Judul pekerjaan") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                EditFormField(label = "Nama Perusahaan") {
                    OutlinedTextField(
                        value = company, onValueChange = { company = it },
                        placeholder = { Text("Nama perusahaan") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                EditFormField(label = "Lokasi") {
                    OutlinedTextField(
                        value = location, onValueChange = { location = it },
                        placeholder = { Text("Lokasi pekerjaan") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                EditFormField(label = "Gaji (Opsional)") {
                    OutlinedTextField(
                        value = salary, onValueChange = { salary = it },
                        placeholder = { Text("cth. Rp 8jt - 12jt") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                EditFormField(label = "Status Lowongan") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { isActive = true },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                if (isActive) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null, modifier = Modifier.padding(end = 6.dp)
                            )
                            Text("Aktif", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { isActive = false },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                if (!isActive) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null, modifier = Modifier.padding(end = 6.dp)
                            )
                            Text("Nonaktif", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                EditFormField(label = "Deskripsi Pekerjaan") {
                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        placeholder = { Text("Deskripsi detail pekerjaan...") },
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        maxLines = 6, minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = {
                if (title.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Judul tidak boleh kosong!"); return@FloatingActionButton }
                if (description.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi tidak boleh kosong!"); return@FloatingActionButton }
                if (company.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Nama perusahaan tidak boleh kosong!"); return@FloatingActionButton }
                if (location.isEmpty()) { AlertHelper.show(alertState, AlertType.ERROR, "Lokasi tidak boleh kosong!"); return@FloatingActionButton }
                onSave(title, description, company, location, salary.ifEmpty { null }, isActive)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = "Simpan Perubahan")
        }
    }

    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = { AlertHelper.dismiss(alertState) },
            title = { Text(alertState.value.type.title, fontWeight = FontWeight.Bold) },
            text = { Text(alertState.value.message) },
            confirmButton = {
                TextButton(onClick = { AlertHelper.dismiss(alertState) }) {
                    Text("OK", fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun EditFormField(
    label: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        content()
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewJobEditUI() {
    DelcomTheme {
        JobEditUI(
            job = ResponseJobData(
                id = "1",
                userId = "1",
                title = "Software Engineer",
                description = "Develop apps",
                company = "Tech Corp",
                location = "Jakarta",
                salary = "Rp 10jt",
                isActive = true,
                logo = null,
                urlLogo = "",
                createdAt = "",
                updatedAt = ""
            ),
            onSave = { _, _, _, _, _, _ -> }
        )
    }
}
