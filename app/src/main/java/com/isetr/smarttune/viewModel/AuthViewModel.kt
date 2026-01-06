// viewmodel/AuthViewModel.kt
package com.isetr.smarttune.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.smarttune.data.ArtistRequest
import com.isetr.smarttune.data.User
import com.isetr.smarttune.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class SuccessUser(val user: User) : AuthUiState()
    data class SuccessArtist(val artistRequest: ArtistRequest) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application.applicationContext)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Tous les champs sont obligatoires")
            return
        }
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            result.fold(
                onSuccess = { _uiState.value = AuthUiState.SuccessUser(it) },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Erreur de connexion") }
            )
        }
    }

    fun registerUser(username: String, nom: String?, prenom: String?, email: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.registerUser(username, nom, prenom, email, password)
            result.fold(
                onSuccess = { _uiState.value = AuthUiState.SuccessUser(it) },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Inscription échouée") }
            )
        }
    }

    fun registerArtist(
        username: String, nom: String, prenom: String, email: String,
        numTel: String?, age: Int, genre: String, password: String,
        bio: String, pdfFile: File
    ) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = repository.registerArtist(username, nom, prenom, email, numTel, age, genre, password, bio, pdfFile)
            result.fold(
                onSuccess = { _uiState.value = AuthUiState.SuccessArtist(it) },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Demande artiste échouée") }
            )
        }
    }

    fun resetState() { _uiState.value = AuthUiState.Idle }
}