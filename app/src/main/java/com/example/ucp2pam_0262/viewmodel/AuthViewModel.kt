package com.example.ucp2pam_0262.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0262.R
import com.example.ucp2pam_0262.model.local.TokenManager
import com.example.ucp2pam_0262.model.remote.RetrofitClient
import com.ternakku.app.model.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false,
    val registerSuccessMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val tokenManager = TokenManager(appContext)
    private val repository = AuthRepository(
        context = appContext,
        apiService = RetrofitClient.getApiService(appContext),
        tokenManager = tokenManager
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun getUsername(): String = repository.getUsername()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_email_empty)) }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_email_invalid)) }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_password_empty)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, loginSuccess = false) }
            val result = repository.login(cleanEmail, password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, loginSuccess = true, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: appContext.getString(R.string.err_login_failed)
                    )
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.length < 3) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_username_min)) }
            return
        }
        if (cleanUsername.contains(" ")) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_username_space)) }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_email_invalid)) }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = appContext.getString(R.string.err_password_min)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccessMessage = null) }
            val result = repository.register(cleanUsername, cleanEmail, password)
            result.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        registerSuccessMessage = res.message,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: appContext.getString(R.string.err_register_failed)
                    )
                }
            }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(errorMessage = null, loginSuccess = false, registerSuccessMessage = null)
        }
    }
}
