package es.lasalle.showstream.ui.register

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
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

@Composable
fun RegisterRoute(
    onRegistered: () -> Unit,
    onNavigateUp: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RegisterEffect.NavigateToLogin -> onRegistered()
                is RegisterEffect.ShowMessage -> launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                }
            }
        }
    }

    RegisterScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        onNavigateUp = onNavigateUp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (RegisterEvent) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onEvent(RegisterEvent.Submit)
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.REGISTER_SCREEN),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_up),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                AuthHeader(
                    title = stringResource(R.string.register_title),
                    subtitle = stringResource(R.string.register_subtitle),
                    modifier = Modifier.padding(bottom = spacing.large),
                )
                EmailField(
                    value = uiState.email,
                    onValueChange = { onEvent(RegisterEvent.EmailChanged(it)) },
                    error = uiState.emailError,
                    enabled = !uiState.isLoading,
                )
                PasswordField(
                    value = uiState.password,
                    onValueChange = { onEvent(RegisterEvent.PasswordChanged(it)) },
                    label = stringResource(R.string.field_password),
                    error = uiState.passwordError,
                    isVisible = uiState.isPasswordVisible,
                    onToggleVisibility = { onEvent(RegisterEvent.TogglePasswordVisibility) },
                    enabled = !uiState.isLoading,
                    imeAction = ImeAction.Next,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                )
                PasswordField(
                    value = uiState.repeatPassword,
                    onValueChange = { onEvent(RegisterEvent.RepeatPasswordChanged(it)) },
                    label = stringResource(R.string.field_repeat_password),
                    error = uiState.repeatPasswordError,
                    isVisible = uiState.isPasswordVisible,
                    onToggleVisibility = { onEvent(RegisterEvent.TogglePasswordVisibility) },
                    enabled = !uiState.isLoading,
                    imeAction = ImeAction.Done,
                    onImeAction = submit,
                    emptyErrorRes = R.string.error_repeat_empty,
                )
                Button(
                    onClick = submit,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(top = spacing.small),
                ) {
                    if (uiState.isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = stringResource(R.string.registering),
                                modifier = Modifier.padding(start = spacing.small),
                            )
                        }
                    } else {
                        Text(stringResource(R.string.action_register))
                    }
                }
                TextButton(
                    onClick = onNavigateUp,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_go_login))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterPreview() {
    ShowStreamTheme {
        RegisterScreen(
            uiState = RegisterUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
            onNavigateUp = {},
        )
    }
}
