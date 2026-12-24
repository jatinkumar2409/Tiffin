package com.igurus.tiffin.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.igurus.tiffin.ui.theme.TiffinTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful route connecting [AuthViewModel] to [AuthScreen].
 */
@Composable
fun AuthRoute(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.authenticatedUser) {
        if (uiState.authenticatedUser != null) {
            onAuthSuccess()
            viewModel.consumeAuthSuccess()
        }
    }

    AuthScreen(
        uiState = uiState,
        onModeChange = viewModel::onModeChange,
        onNameChange = viewModel::onNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onSubmit = viewModel::submit,
        modifier = modifier
    )
}

/**
 * Stateless authentication screen supporting Sign In and Create Account flows.
 */
@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onModeChange: (AuthMode) -> Unit,
    onNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSignUp = uiState.mode == AuthMode.SIGN_UP
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Emblem
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TiffinBoxIcon(
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Tiffin",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Create Account to book your slot",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Mode switcher
            AuthModeToggle(
                selectedMode = uiState.mode,
                onModeChange = onModeChange
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Full Name field (Sign Up only)
            AnimatedVisibility(visible = isSignUp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Aarav Sharma") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Username field
            OutlinedTextField(
                value = uiState.username,
                onValueChange = onUsernameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Username") },
                placeholder = { Text("Choose or enter your username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password field
            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                placeholder = { Text(if (isSignUp) "At least 4 characters" else "Enter your password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                visualTransformation = if (uiState.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier.semantics {
                            contentDescription = if (uiState.isPasswordVisible) {
                                "Hide password"
                            } else {
                                "Show password"
                            }
                        }
                    ) {
                        PasswordEyeIcon(
                            isVisible = uiState.isPasswordVisible,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (uiState.isSubmitEnabled) {
                            onSubmit()
                        }
                    }
                )
            )

            // Error banner
            AnimatedVisibility(visible = uiState.errorMessage != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Submit CTA
            Button(
                onClick = onSubmit,
                enabled = uiState.isSubmitEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isSignUp) "Creating account…" else "Signing in…",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = if (isSignUp) "Create Account" else "Sign In",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Alternate mode link
            TextButton(
                onClick = {
                    onModeChange(if (isSignUp) AuthMode.SIGN_IN else AuthMode.SIGN_UP)
                }
            ) {
                Text(
                    text = if (isSignUp) {
                        "Already have an account? Sign In"
                    } else {
                        "New to Tiffin? Create an account"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AuthModeToggle(
    selectedMode: AuthMode,
    onModeChange: (AuthMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AuthModeTab(
                label = "Sign In",
                selected = selectedMode == AuthMode.SIGN_IN,
                onClick = { onModeChange(AuthMode.SIGN_IN) },
                modifier = Modifier.weight(1f)
            )
            AuthModeTab(
                label = "Create Account",
                selected = selectedMode == AuthMode.SIGN_UP,
                onClick = { onModeChange(AuthMode.SIGN_UP) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
private fun TiffinBoxIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.08f
        // Handle arc
        drawLine(
            color = tint,
            start = Offset(size.width * 0.34f, size.height * 0.22f),
            end = Offset(size.width * 0.66f, size.height * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.34f, size.height * 0.22f),
            end = Offset(size.width * 0.34f, size.height * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.66f, size.height * 0.22f),
            end = Offset(size.width * 0.66f, size.height * 0.34f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Stacked tiffin containers
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.2f, size.height * 0.34f),
            size = Size(size.width * 0.6f, size.height * 0.24f),
            cornerRadius = CornerRadius(size.minDimension * 0.08f, size.minDimension * 0.08f),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.2f, size.height * 0.58f),
            size = Size(size.width * 0.6f, size.height * 0.24f),
            cornerRadius = CornerRadius(size.minDimension * 0.08f, size.minDimension * 0.08f),
            style = Stroke(width = stroke)
        )
    }
}

@Composable
private fun PasswordEyeIcon(
    isVisible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.1f
        val path = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.5f)
            quadraticTo(
                size.width * 0.5f,
                size.height * 0.12f,
                size.width * 0.92f,
                size.height * 0.5f
            )
            quadraticTo(
                size.width * 0.5f,
                size.height * 0.88f,
                size.width * 0.08f,
                size.height * 0.5f
            )
        }
        drawPath(path = path, color = tint, style = Stroke(width = stroke))
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.5f, size.height * 0.5f)
        )
        if (!isVisible) {
            drawLine(
                color = tint,
                start = Offset(size.width * 0.16f, size.height * 0.84f),
                end = Offset(size.width * 0.84f, size.height * 0.16f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(name = "Auth Sign In (Light)", showBackground = true)
@Composable
private fun AuthSignInLightPreview() {
    TiffinTheme(darkTheme = false) {
        AuthScreen(
            uiState = AuthUiState(
                mode = AuthMode.SIGN_IN,
                username = "aarav"
            ),
            onModeChange = {},
            onNameChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {}
        )
    }
}

@Preview(name = "Auth Sign In (Dark)", showBackground = true)
@Composable
private fun AuthSignInDarkPreview() {
    TiffinTheme(darkTheme = true) {
        AuthScreen(
            uiState = AuthUiState(
                mode = AuthMode.SIGN_IN,
                username = "aarav"
            ),
            onModeChange = {},
            onNameChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {}
        )
    }
}

@Preview(name = "Auth Sign Up (Light)", showBackground = true)
@Composable
private fun AuthSignUpLightPreview() {
    TiffinTheme(darkTheme = false) {
        AuthScreen(
            uiState = AuthUiState(
                mode = AuthMode.SIGN_UP,
                name = "Aarav Sharma",
                username = "aarav",
                password = "secret"
            ),
            onModeChange = {},
            onNameChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {}
        )
    }
}

@Preview(name = "Auth Error State", showBackground = true)
@Composable
private fun AuthErrorPreview() {
    TiffinTheme(darkTheme = false) {
        AuthScreen(
            uiState = AuthUiState(
                mode = AuthMode.SIGN_UP,
                name = "Aarav Sharma",
                username = "aarav",
                password = "secret",
                errorMessage = "Username \"aarav\" is already taken."
            ),
            onModeChange = {},
            onNameChange = {},
            onUsernameChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onSubmit = {}
        )
    }
}
