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
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.RequestAuthLogin
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.RequestAuthLogout
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.RequestAuthRefreshToken
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.RequestAuthRegister
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.data.ResponseAuthLogin
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service.IJobRepository
import org.delcom.pam_2026_ifs23053_proyek1_fe.prefs.AuthTokenDataStore
import javax.inject.Inject

sealed interface AuthUIState {
    object Loading : AuthUIState
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
}

sealed interface AuthActionUIState {
    object Loading : AuthActionUIState
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
}

sealed interface AuthLogoutUIState {
    object Loading : AuthLogoutUIState
    data class Success(val message: String) : AuthLogoutUIState
    data class Error(val message: String) : AuthLogoutUIState
}

data class UIStateAuth(
    val auth: AuthUIState = AuthUIState.Loading,
    val authRegister: AuthActionUIState = AuthActionUIState.Loading,
    val authLogout: AuthLogoutUIState = AuthLogoutUIState.Loading,
    val authRefreshToken: AuthActionUIState = AuthActionUIState.Loading,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: IJobRepository,
    private val tokenDataStore: AuthTokenDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState: StateFlow<UIStateAuth> = _uiState.asStateFlow()

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authRegister = AuthActionUIState.Loading) }
            val result = runCatching {
                repository.postRegister(
                    RequestAuthRegister(name = name, username = username, password = password)
                )
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") AuthActionUIState.Success(response.message)
                    else AuthActionUIState.Error(response.message)
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Register error", e)
                    AuthActionUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(authRegister = result) }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            val result = runCatching {
                repository.postLogin(RequestAuthLogin(username = username, password = password))
            }.fold(
                onSuccess = { response ->
                    Log.d("AuthViewModel", "Login response: $response")
                    if (response.status == "success" && response.data != null) {
                        tokenDataStore.saveAuthToken(response.data.authToken)
                        tokenDataStore.saveRefreshToken(response.data.refreshToken)
                        AuthUIState.Success(response.data)
                    } else {
                        AuthUIState.Error(response.message)
                    }
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Login error", e)
                    AuthUIState.Error(e.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(auth = result) }
        }
    }

    fun logout(authToken: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Loading) }
            val result = runCatching {
                repository.postLogout(RequestAuthLogout(authToken = authToken))
            }.fold(
                onSuccess = { response ->
                    tokenDataStore.clearTokens()
                    if (response.status == "success") {
                        onResult(true, response.message)
                    } else {
                        onResult(false, response.message)
                    }
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Logout error", e)
                    // Even if server call fails, clear local tokens
                    tokenDataStore.clearTokens()
                    onResult(true, "Logged out locally")
                }
            )
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Success("")) }
        }
    }

    fun refreshToken(authToken: String, refreshToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading, authRefreshToken = AuthActionUIState.Loading) }
            val result = runCatching {
                repository.postRefreshToken(RequestAuthRefreshToken(authToken = authToken, refreshToken = refreshToken))
            }.fold(
                onSuccess = { response ->
                    Log.d("AuthViewModel", "Refresh token response: $response")
                    if (response.status == "success" && response.data != null) {
                        tokenDataStore.saveAuthToken(response.data.authToken)
                        tokenDataStore.saveRefreshToken(response.data.refreshToken)
                        Pair(
                            AuthUIState.Success(response.data),
                            AuthActionUIState.Success(response.message)
                        )
                    } else {
                        Pair(
                            AuthUIState.Error(response.message),
                            AuthActionUIState.Error(response.message)
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Refresh token error", e)
                    Pair(
                        AuthUIState.Error(e.message ?: "Unknown error"),
                        AuthActionUIState.Error(e.message ?: "Unknown error")
                    )
                }
            )
            _uiState.update { it.copy(auth = result.first, authRefreshToken = result.second) }
        }
    }

    fun loadTokenFromPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            val authToken = tokenDataStore.getAuthToken()
            val refreshToken = tokenDataStore.getRefreshToken()
            Log.d("AuthViewModel", "Loaded token: $authToken, refresh: $refreshToken")
            val loginState = if (!authToken.isNullOrEmpty() && !refreshToken.isNullOrEmpty()) {
                AuthUIState.Success(ResponseAuthLogin(authToken, refreshToken))
            } else {
                AuthUIState.Error("Token tidak tersedia")
            }
            _uiState.update { it.copy(auth = loginState) }
        }
    }
}