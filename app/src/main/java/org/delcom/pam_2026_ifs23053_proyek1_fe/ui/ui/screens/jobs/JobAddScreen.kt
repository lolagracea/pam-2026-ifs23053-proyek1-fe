package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.screens.jobs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.BottomNavComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.components.TopAppBarComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobActionUIState
import org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels.JobViewModel

@Composable
fun JobAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    authViewModel: AuthViewModel,
    jobViewModel: JobViewModel
) {
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateJob by jobViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var tempJobId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) {
            RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            return@LaunchedEffect
        }
        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
    }

    fun onSave() {
        if (title.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Judul tidak boleh kosong")
            }
            return
        }
        if (description.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Deskripsi tidak boleh kosong")
            }
            return
        }
        if (company.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Nama perusahaan tidak boleh kosong")
            }
            return
        }
        if (location.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Lokasi tidak boleh kosong")
            }
            return
        }
        if (imageUri == null) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Logo perusahaan harus diunggah")
            }
            return
        }

        isLoading = true
        jobViewModel.postJob(
            authToken = authToken!!,
            title = title,
            description = description,
            company = company,
            location = location,
            salary = salary.ifEmpty { null },
            isActive = isActive
        )
    }

    LaunchedEffect(uiStateJob.jobAdd) {
        when (val state = uiStateJob.jobAdd) {
            is JobActionUIState.Success -> {
                if (state.jobId != null && imageUri != null) {
                    tempJobId = state.jobId
                    val filePart = ToolsHelper.uriToMultipart(context, imageUri!!, "file")
                    jobViewModel.putJobLogo(authToken!!, state.jobId, filePart)
                } else {
                    CoroutineScope(Dispatchers.Main).launch {
                        SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Gagal mendapatkan ID lowongan")
                    }
                    isLoading = false
                }
            }
            is JobActionUIState.Error -> {
                CoroutineScope(Dispatchers.Main).launch {
                    SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, state.message)
                }
                isLoading = false
            }
            else -> {}
        }
    }

    LaunchedEffect(uiStateJob.jobChangeLogo) {
        when (val state = uiStateJob.jobChangeLogo) {
            is JobActionUIState.Success -> {
                CoroutineScope(Dispatchers.Main).launch {
                    SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, "Lowongan berhasil ditambahkan")
                }
                RouteHelper.to(navController = navController, destination = ConstHelper.RouteNames.Jobs.path, removeBackStack = true)
                isLoading = false
            }
            is JobActionUIState.Error -> {
                CoroutineScope(Dispatchers.Main).launch {
                    SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Lowongan ditambahkan, tetapi logo gagal diupload: ${state.message}")
                }
                RouteHelper.to(navController = navController, destination = ConstHelper.RouteNames.Jobs.path, removeBackStack = true)
                isLoading = false
            }
            else -> {}
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBarComponent(
            navController = navController,
            title = "Tambah Lowongan",
            showBackButton = true
        )
        Box(modifier = Modifier.weight(1f)) {
            JobAddUI(
                title = title,
                onTitleChange = { title = it },
                description = description,
                onDescriptionChange = { description = it },
                company = company,
                onCompanyChange = { company = it },
                location = location,
                onLocationChange = { location = it },
                salary = salary,
                onSalaryChange = { salary = it },
                isActive = isActive,
                onIsActiveChange = { isActive = it },
                imageUri = imageUri,
                onImageSelected = { uri -> imageUri = uri },
                onSave = { onSave() }
            )
        }
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun JobAddUI(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    company: String,
    onCompanyChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit,
    salary: String,
    onSalaryChange: (String) -> Unit,
    isActive: Boolean,
    onIsActiveChange: (Boolean) -> Unit,
    imageUri: Uri?,
    onImageSelected: (Uri) -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { onImageSelected(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Section title
        Text(
            text = "Informasi Lowongan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Logo picker card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            elevation = CardDefaults.cardElevation(0.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (imageUri != null)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (imageUri != null) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Logo Perusahaan",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Logo terpilih",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ketuk untuk mengganti",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Pilih Logo",
                            modifier = Modifier.size(26.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Pilih Logo Perusahaan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Wajib diunggah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Form card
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
                FormField(label = "Judul Lowongan") {
                    OutlinedTextField(
                        value = title, onValueChange = onTitleChange,
                        placeholder = { Text("cth. Software Engineer") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                FormField(label = "Nama Perusahaan") {
                    OutlinedTextField(
                        value = company, onValueChange = onCompanyChange,
                        placeholder = { Text("cth. PT Teknologi Maju") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                FormField(label = "Lokasi") {
                    OutlinedTextField(
                        value = location, onValueChange = onLocationChange,
                        placeholder = { Text("cth. Jakarta, Indonesia") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
                FormField(label = "Gaji (Opsional)") {
                    OutlinedTextField(
                        value = salary, onValueChange = onSalaryChange,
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

                // Status toggle
                FormField(label = "Status Lowongan") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatusToggleButton(
                            label = "Aktif",
                            selected = isActive,
                            onClick = { onIsActiveChange(true) },
                            modifier = Modifier.weight(1f)
                        )
                        StatusToggleButton(
                            label = "Nonaktif",
                            selected = !isActive,
                            onClick = { onIsActiveChange(false) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                FormField(label = "Deskripsi Pekerjaan") {
                    OutlinedTextField(
                        value = description, onValueChange = onDescriptionChange,
                        placeholder = { Text("Jelaskan detail pekerjaan...") },
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                        maxLines = 6,
                        minLines = 3,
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
            onClick = onSave,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = "Simpan Lowongan")
        }
    }
}

@Composable
private fun FormField(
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

@Composable
private fun StatusToggleButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}
