package com.financia.mobile.ui.screens.login

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.model.Resource
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.util.BiometricAuthenticator
import com.financia.mobile.util.ValidationUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val successUserId: String? = null,
    val isBiometricAvailable: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepo: FirebaseAuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun checkBiometricAvailability(context: Context) {
        val hasHardware = BiometricAuthenticator.isBiometricAvailable(context)
        val hasCredentials = authRepo.sessionManager.isBiometricEnabled()
        _state.update { it.copy(isBiometricAvailable = hasHardware && hasCredentials) }
    }

    fun loginWithBiometrics(activity: FragmentActivity) {
        BiometricAuthenticator.prompt(
            activity = activity,
            onSuccess = {
                val creds = authRepo.sessionManager.getSavedCredentials()
                if (creds != null) {
                    performLogin(creds.first, creds.second)
                } else {
                    _state.update { it.copy(error = "No hay credenciales guardadas") }
                }
            },
            onError = { msg ->
                _state.update { it.copy(error = "Error biométrico: $msg") }
            }
        )
    }

    fun onEmailChange(email: String) { _state.update { it.copy(email = email, error = null) } }
    fun onPasswordChange(pass: String) { _state.update { it.copy(password = pass, error = null) } }

    fun login() {
        val emailError = ValidationUtil.validateEmail(_state.value.email)
        val passError = ValidationUtil.validatePassword(_state.value.password)
        if (emailError != null) { _state.update { it.copy(error = emailError) }; return }
        if (passError != null) { _state.update { it.copy(error = passError) }; return }

        performLogin(_state.value.email, _state.value.password)
    }

    private fun performLogin(email: String, pass: String) {
        viewModelScope.launch {
            authRepo.loginUser(email, pass).collect { result ->
                when (result) {
                    is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> {
                        // Guardamos credenciales seguras para la próxima
                        authRepo.sessionManager.saveCredentials(email, pass)
                        _state.update { it.copy(isSuccess = true, isLoading = false, error = null, successUserId = result.data) }
                    }
                    is Resource.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
                }
            }
        }
    }

    fun register() {
        val emailError = ValidationUtil.validateEmail(_state.value.email)
        val passError = ValidationUtil.validatePassword(_state.value.password)
        if (emailError != null) { _state.update { it.copy(error = emailError) }; return }
        if (passError != null) { _state.update { it.copy(error = passError) }; return }

        viewModelScope.launch {
            authRepo.registerUser(_state.value.email, _state.value.password).collect { result ->
                when (result) {
                    is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                    is Resource.Success -> {
                        authRepo.sessionManager.saveCredentials(_state.value.email, _state.value.password)
                        _state.update { it.copy(isSuccess = true, isLoading = false, error = null, successUserId = result.data) }
                    }
                    is Resource.Error -> _state.update { it.copy(error = result.message, isLoading = false) }
                }
            }
        }
    }

    fun resetState() { _state.update { LoginUiState() } }
}
