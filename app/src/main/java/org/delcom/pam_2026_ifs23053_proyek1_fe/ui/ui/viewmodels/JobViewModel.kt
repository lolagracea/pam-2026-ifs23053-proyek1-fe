package org.delcom.pam_2026_ifs23053_proyek1_fe.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.*
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service.IJobRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    object Loading : ProfileUIState
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
}

sealed interface JobsUIState {
    object Loading : JobsUIState
    data class Success(val data: List<ResponseJobData>, val hasMore: Boolean = true) : JobsUIState
    data class Error(val message: String) : JobsUIState
}

sealed interface JobUIState {
    object Loading : JobUIState
    data class Success(val data: ResponseJobData) : JobUIState
    data class Error(val message: String) : JobUIState
}

sealed interface JobActionUIState {
    object Loading : JobActionUIState
    data class Success(val message: String, val jobId: String? = null) : JobActionUIState
    data class Error(val message: String) : JobActionUIState
}

data class UIStateJob(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val jobs: JobsUIState = JobsUIState.Loading,
    val job: JobUIState = JobUIState.Loading,
    val jobAdd: JobActionUIState = JobActionUIState.Loading,
    val jobChange: JobActionUIState = JobActionUIState.Loading,
    val jobDelete: JobActionUIState = JobActionUIState.Loading,
    val jobChangeLogo: JobActionUIState = JobActionUIState.Loading,
    val currentOffset: Int = 0,
    val isLoadingMore: Boolean = false
)

@HiltViewModel
class JobViewModel @Inject constructor(
    private val repository: IJobRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateJob())
    val uiState: StateFlow<UIStateJob> = _uiState.asStateFlow()

    // Profile
    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            val result = runCatching {
                repository.getUserMe(authToken)
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        ProfileUIState.Success(response.data.user)
                    } else {
                        ProfileUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    ProfileUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(profile = result) }
        }
    }

    suspend fun updateUserProfile(authToken: String, request: RequestUserChange): Boolean {
        return runCatching {
            repository.putUserMe(authToken, request)
        }.fold(
            onSuccess = { response -> response.status == "success" },
            onFailure = { false }
        )
    }

    // Jobs with pagination & filters
    fun getAllJobs(
        authToken: String,
        search: String = "",
        isActive: Boolean? = null,
        location: String? = null,
        company: String? = null,
        reset: Boolean = true
    ) {
        viewModelScope.launch {
            if (reset) {
                _uiState.update {
                    it.copy(
                        jobs = JobsUIState.Loading,
                        currentOffset = 0,
                        isLoadingMore = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoadingMore = true) }
            }

            val offset = if (reset) 0 else _uiState.value.currentOffset
            val limit = 10

            val result = runCatching {
                repository.getJobs(
                    authToken = authToken,
                    search = search,
                    isActive = isActive,
                    location = location,
                    company = company,
                    offset = offset,
                    limit = limit
                )
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        val newJobs = response.data.jobs
                        val hasMore = newJobs.size == limit
                        val currentJobs = if (reset) emptyList() else (uiState.value.jobs as? JobsUIState.Success)?.data ?: emptyList()
                        val updatedJobs = currentJobs + newJobs
                        JobsUIState.Success(updatedJobs, hasMore)
                    } else {
                        JobsUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobsUIState.Error(e.message ?: "Unknown error")
                }
            )

            _uiState.update {
                it.copy(
                    jobs = result,
                    currentOffset = if (result is JobsUIState.Success) it.currentOffset + result.data.size else it.currentOffset,
                    isLoadingMore = false
                )
            }
        }
    }

    fun loadMoreJobs(
        authToken: String,
        search: String = "",
        isActive: Boolean? = null,
        location: String? = null,
        company: String? = null
    ) {
        val currentState = _uiState.value
        if (currentState.isLoadingMore) return
        val currentJobs = (currentState.jobs as? JobsUIState.Success) ?: return
        if (!currentJobs.hasMore) return

        getAllJobs(authToken, search, isActive, location, company, reset = false)
    }

    fun postJob(authToken: String, title: String, description: String, company: String, location: String, salary: String?, isActive: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(jobAdd = JobActionUIState.Loading) }
            val result = runCatching {
                repository.postJob(
                    authToken = authToken,
                    RequestJob(title, description, company, location, salary, isActive)
                )
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        JobActionUIState.Success(response.message, response.data.jobId)
                    } else {
                        JobActionUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobActionUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(jobAdd = result) }
        }
    }

    fun putJobLogo(authToken: String, jobId: String, file: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.update { it.copy(jobChangeLogo = JobActionUIState.Loading) }
            val result = runCatching {
                repository.putJobLogo(authToken, jobId, file)
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") {
                        JobActionUIState.Success(response.message)
                    } else {
                        JobActionUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobActionUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(jobChangeLogo = result) }
        }
    }

    fun getJobById(authToken: String, jobId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(job = JobUIState.Loading) }
            val result = runCatching {
                repository.getJobById(authToken, jobId)
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success" && response.data != null) {
                        JobUIState.Success(response.data.job)
                    } else {
                        JobUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(job = result) }
        }
    }

    fun putJob(authToken: String, jobId: String, title: String, description: String, company: String, location: String, salary: String?, isActive: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(jobChange = JobActionUIState.Loading) }
            val result = runCatching {
                repository.putJob(
                    authToken = authToken,
                    jobId = jobId,
                    RequestJob(title, description, company, location, salary, isActive)
                )
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") {
                        JobActionUIState.Success(response.message)
                    } else {
                        JobActionUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobActionUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(jobChange = result) }
        }
    }

    fun deleteJob(authToken: String, jobId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(jobDelete = JobActionUIState.Loading) }
            val result = runCatching {
                repository.deleteJob(authToken, jobId)
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") {
                        JobActionUIState.Success(response.message)
                    } else {
                        JobActionUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    JobActionUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(jobDelete = result) }
        }
    }
}