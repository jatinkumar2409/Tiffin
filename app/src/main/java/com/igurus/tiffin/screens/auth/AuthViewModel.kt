package com.igurus.tiffin.screens.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igurus.tiffin.core.Analytics
import com.igurus.tiffin.core.AnalyticsEvents
import com.igurus.tiffin.core.datastore.SessionManager
import com.igurus.tiffin.repos.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel handling Sign In / Sign Up validation, Room persistence via [AuthRepository],
 * and saving active user sessions to [SessionManager].
 */
class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
    private val analytics: Analytics,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            mode = savedStateHandle.get<String>(KEY_MODE)
                ?.let { runCatching { AuthMode.valueOf(it) }.getOrNull() }
                ?: AuthMode.SIGN_IN,
            name = savedStateHandle.get<String>(KEY_NAME).orEmpty(),
            username = savedStateHandle.get<String>(KEY_USERNAME).orEmpty()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onModeChange(mode: AuthMode) {
        savedStateHandle[KEY_MODE] = mode.name
        _uiState.update {
            it.copy(
                mode = mode,
                errorMessage = null
            )
        }
    }

    fun onNameChange(value: String) {
        savedStateHandle[KEY_NAME] = value
        _uiState.update {
            it.copy(
                name = value,
                errorMessage = null
            )
        }
    }

    fun onUsernameChange(value: String) {
        savedStateHandle[KEY_USERNAME] = value
        _uiState.update {
            it.copy(
                username = value,
                errorMessage = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update {
            it.copy(isPasswordVisible = !it.isPasswordVisible)
        }
    }

    fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = when (current.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(
                    username = current.username,
                    password = current.password
                )

                AuthMode.SIGN_UP -> authRepository.createUser(
                    name = current.name,
                    username = current.username,
                    password = current.password
                )
            }

            result
                .onSuccess { user ->
                    sessionManager.saveSession(
                        uid = user.uid,
                        name = user.name
                    )
                    if (current.mode == AuthMode.SIGN_IN) {
                        analytics.logEvent(
                            name = AnalyticsEvents.USER_SIGNED_IN,
                            properties = mapOf(
                                "uid" to user.uid,
                                "username" to user.username
                            )
                        )
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            errorMessage = null,
                            authenticatedUser = user
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message?.takeIf { msg -> msg.isNotBlank() }
                                ?: "Authentication failed. Please try again."
                        )
                    }
                }
        }
    }

    fun consumeAuthSuccess() {
        _uiState.update {
            it.copy(authenticatedUser = null)
        }
    }

    private companion object {
        const val KEY_MODE = "auth_mode"
        const val KEY_NAME = "auth_name"
        const val KEY_USERNAME = "auth_username"
    }
}
