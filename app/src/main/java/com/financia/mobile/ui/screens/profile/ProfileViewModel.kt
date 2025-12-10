package com.financia.mobile.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.local.dao.UserDao
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.ui.theme.ThemeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val email: String = "",
    val isBiometricEnabled: Boolean = false,
    val isDarkMode: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    // Necesitamos pasar el ThemeViewModel desde la UI o inyectarlo si estuviera disponible
    // Por simplicidad, actualizaremos la preferencia y la UI reaccionará

    fun loadUserProfile() {
        val userId = authRepository.getCurrentUserId() ?: return
        val session = authRepository.sessionManager

        viewModelScope.launch {
            val user = userDao.getUserById(userId)
            _state.update {
                it.copy(
                    name = user?.nombre ?: "Usuario",
                    email = user?.email ?: "",
                    isBiometricEnabled = session.isBiometricEnabled(),
                    isDarkMode = session.isDarkMode()
                )
            }
        }
    }

    fun updateName(newName: String) {
        _state.update { it.copy(name = newName) }
        // Aquí podrías guardar el nuevo nombre en Room y Firestore
    }

    fun toggleBiometric(enabled: Boolean) {
        authRepository.sessionManager.setBiometricEnabled(enabled)
        _state.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun toggleDarkMode(enabled: Boolean, themeViewModel: ThemeViewModel) {
        authRepository.sessionManager.setDarkMode(enabled)
        themeViewModel.setDarkMode(enabled) // Actualiza el tema global
        _state.update { it.copy(isDarkMode = enabled) }
    }

    fun logout() {
        authRepository.logout()
    }
}
