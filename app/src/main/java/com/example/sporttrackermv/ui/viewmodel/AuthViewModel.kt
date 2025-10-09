package com.example.sporttrackermv.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sporttrackermv.di.AuthRepository
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel responsible for handling user authentication logic.
 *
 * It communicates with the [AuthRepository] to perform sign-in, sign-out,
 * and user session management, and exposes authentication state to the UI.
 *
 * @property authRepo The [AuthRepository] used for authentication operations.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {

    data class UiState(
        val user: FirebaseUser? = null,
        val loading: Boolean = true, // start as loading until first auth event
        val error: String? = null
    )

    private val _authUiStateFlow = MutableStateFlow(UiState())
    val authUiStateFlow = _authUiStateFlow.asStateFlow()

    init {
        viewModelScope.launch {
            authRepo.userFlow.collect { u ->
                _authUiStateFlow.update { it.copy(user = u, error = null) }
            }
        }
    }

    fun signOut() = authRepo.signOut()

    fun onGoogleIdToken(token: String) {
        viewModelScope.launch {
            _authUiStateFlow.update { it.copy(loading = true, error = null) }
            authRepo.signInGoogle(token)
                .onFailure {
                    _authUiStateFlow.update {
                        it.copy(
                            error = it.error ?: "Sign-in failed"
                        )
                    }
                }
            _authUiStateFlow.update { it.copy(loading = false) }
        }
    }
}
