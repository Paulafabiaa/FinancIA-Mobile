package com.financia.mobile.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.model.Resource
import com.financia.mobile.data.repository.FirebaseAuthRepository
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
    val successUserId: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepo: FirebaseAuthRepository  // ← CAMBIÓ AQUÍ
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChange(pass: String) {
        _state.update { it.copy(password = pass, error = null) }
    }

    fun login() {
        val emailError = ValidationUtil.validateEmail(_state.value.email)
        val passError = ValidationUtil.validatePassword(_state.value.password)

        if (emailError != null) {
            _state.update { it.copy(error = emailError) }
            return
        }
        if (passError != null) {
            _state.update { it.copy(error = passError) }
            return
        }

        viewModelScope.launch {
            authRepo.loginUser(_state.value.email, _state.value.password).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true, error = null) }
                        println("DEBUG - LoginViewModel.login: LOADING")
                    }
                    is Resource.Success -> {
                        val userId = result.data
                        println("DEBUG - LoginViewModel.login: SUCCESS userId='$userId'")
                        _state.update { it.copy(
                            isSuccess = true,
                            isLoading = false,
                            error = null,
                            successUserId = userId
                        ) }
                    }
                    is Resource.Error -> {
                        println("DEBUG - LoginViewModel.login: ERROR ${result.message}")
                        _state.update { it.copy(error = result.message, isLoading = false) }
                    }
                }
            }
        }
    }

    fun register() {
        val emailError = ValidationUtil.validateEmail(_state.value.email)
        val passError = ValidationUtil.validatePassword(_state.value.password)

        if (emailError != null) {
            _state.update { it.copy(error = emailError) }
            return
        }
        if (passError != null) {
            _state.update { it.copy(error = passError) }
            return
        }

        viewModelScope.launch {
            authRepo.registerUser(_state.value.email, _state.value.password).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true, error = null) }
                        println("DEBUG - LoginViewModel.register: LOADING")
                    }
                    is Resource.Success -> {
                        val userId = result.data
                        println("DEBUG - LoginViewModel.register: SUCCESS userId='$userId'")
                        _state.update { it.copy(
                            isSuccess = true,
                            isLoading = false,
                            error = null,
                            successUserId = userId
                        ) }
                    }
                    is Resource.Error -> {
                        println("DEBUG - LoginViewModel.register: ERROR ${result.message}")
                        _state.update { it.copy(error = result.message, isLoading = false) }
                    }
                }
            }
        }
    }

    fun resetState() {
        _state.update { LoginUiState() }
    }
}
