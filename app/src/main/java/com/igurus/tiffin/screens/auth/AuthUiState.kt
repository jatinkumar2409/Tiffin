package com.igurus.tiffin.screens.auth

import com.igurus.tiffin.core.room.entities.User

/**
 * Active mode displayed on the authentication screen.
 */
enum class AuthMode {
    SIGN_IN,
    SIGN_UP
}

/**
 * Represents the UI state for [AuthScreen].
 */
data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authenticatedUser: User? = null
) {
    val isSubmitEnabled: Boolean
        get() = !isLoading &&
            username.isNotBlank() &&
            password.isNotEmpty() &&
            (mode == AuthMode.SIGN_IN || name.isNotBlank())
}
