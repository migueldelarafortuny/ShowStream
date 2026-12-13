package es.lasalle.showstream.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.lasalle.showstream.R
import es.lasalle.showstream.ui.components.AuthHeader
import es.lasalle.showstream.ui.components.EmailField
import es.lasalle.showstream.ui.components.PasswordField
import es.lasalle.showstream.ui.components.TestTags
import es.lasalle.showstream.ui.theme.LocalSpacing
import es.lasalle.showstream.ui.theme.ShowStreamTheme
import kotlinx.coroutines.launch

/** Route: crea el ViewModel, recoge estado y efectos, y conecta los eventos. */
@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onGoToRegister: (() -> Unit)? = null, // null: sin enlace a Registro (Tarea 9)
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToShows -> onLoginSuccess()
                is LoginEffect.ShowMessage -> launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                }
            }
        }
    }

    LoginScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onGoToRegister = onGoToRegister,
    )
}

/** Screen: solo pinta el estado y avisa de los eventos. */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (LoginEvent) -> Unit,
    onGoToRegister: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onEvent(LoginEvent.Submit)
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.LOGIN_SCREEN),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                AuthHeader(
                    title = stringResource(R.string.login_title),
                    subtitle = stringResource(R.string.login_subtitle),
                    modifier = Modifier.padding(bottom = spacing.large),
                )
                EmailField(
                    value = uiState.email,
                    onValueChange = { onEvent(LoginEvent.EmailChanged(it)) },
                    error = uiState.emailError,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.testTag(TestTags.LOGIN_EMAIL),
                )
                PasswordField(
                    value = uiState.password,
                    onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                    label = stringResource(R.string.field_password),
                    error = uiState.passwordError,
                    isVisible = uiState.isPasswordVisible,
                    onToggleVisibility = { onEvent(LoginEvent.TogglePasswordVisibility) },
                    enabled = !uiState.isLoading,
                    imeAction = ImeAction.Done,
                    onImeAction = submit,
                    modifier = Modifier.testTag(TestTags.LOGIN_PASSWORD),
                )
                Button(
                    onClick = submit,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(top = spacing.small)
                        .testTag(TestTags.LOGIN_BUTTON),
                ) {
                    if (uiState.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = stringResource(R.string.logging_in),
                                modifier = Modifier.padding(start = spacing.small),
                            )
                        }
                    } else {
                        Text(stringResource(R.string.action_login))
                    }
                }
                if (onGoToRegister != null) {
                    TextButton(
                        onClick = onGoToRegister,
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.action_go_register))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() {
    ShowStreamTheme {
        LoginScreen(
            uiState = LoginUiState(email = "admin@lasalle.es"),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onGoToRegister = {},
        )
    }
}
