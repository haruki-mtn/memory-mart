package jp.ac.memorymart.ui.auth

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthInput
import jp.ac.memorymart.data.auth.AuthMessages
import jp.ac.memorymart.ui.market.MarketPageBar
import jp.ac.memorymart.ui.market.MarketStyle
import jp.ac.memorymart.ui.theme.LikeRed
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private val formPadding = 16.dp

@Composable
fun AuthRoute(
    configured: Boolean,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BackHandler(enabled = state.submitting) {}
    AuthScreen(
        configured = configured,
        state = state,
        onMode = viewModel::onMode,
        onEmail = viewModel::onEmail,
        onPassword = viewModel::onPassword,
        onDisplayName = viewModel::onDisplayName,
        onSubmit = { viewModel.submit(onSuccess) },
        onBack = onBack,
    )
}

@Composable
private fun AuthScreen(
    configured: Boolean,
    state: AuthFormState,
    onMode: (AuthMode) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onDisplayName: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
) {
    val focus = LocalFocusManager.current
    val submit = {
        focus.clearFocus()
        onSubmit()
    }
    val signUp = state.mode == AuthMode.SignUp
    val colors = MaterialTheme.colorScheme
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            MarketPageBar(
                stringResource(R.string.auth_link_signed_out), onBack,
                centered = true, backEnabled = !state.submitting,
            )
        },
        bottomBar = {
            if (configured) {
                Surface(color = colors.surface, modifier = Modifier.navigationBarsPadding()) {
                    Button(
                        onClick = submit,
                        enabled = !state.submitting,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = formPadding, vertical = 12.dp)
                            .heightIn(min = MarketStyle.minTouchTarget),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.secondary, contentColor = colors.onSecondary),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (state.submitting) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.onSurfaceVariant)
                            }
                            Text(stringResource(when {
                                state.submitting -> R.string.auth_submitting
                                signUp -> R.string.auth_submit_sign_up
                                else -> R.string.auth_submit_sign_in
                            }))
                        }
                    }
                }
            }
        },
    ) { padding ->
        val content = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
        if (!configured) {
            CloudUnavailable(onBack, content)
        } else {
            Column(content) {
                TabRow(selectedTabIndex = state.mode.ordinal, containerColor = colors.surface) {
                    AuthMode.entries.forEach { mode ->
                        Tab(
                            selected = state.mode == mode,
                            enabled = !state.submitting,
                            onClick = {
                                focus.clearFocus()
                                onMode(mode)
                            },
                            modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                            text = {
                                Text(stringResource(
                                    if (mode == AuthMode.SignIn) R.string.auth_tab_sign_in else R.string.auth_tab_sign_up,
                                ))
                            },
                        )
                    }
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = formPadding, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    key(state.mode) {
                        val fields = state.fields
                        if (signUp) {
                            AuthField(
                                R.string.auth_display_name, fields.displayName, onDisplayName,
                                keyboardType = KeyboardType.Text, enabled = !state.submitting,
                                check = AuthInput::checkDisplayName, hint = R.string.auth_display_name_rule,
                            )
                        }
                        AuthField(
                            R.string.auth_email, fields.email, onEmail,
                            keyboardType = KeyboardType.Email, enabled = !state.submitting,
                            check = AuthInput::checkEmail,
                            submittedError = state.banner?.takeIf { it == AuthMessages.INVALID_EMAIL },
                        )
                        AuthField(
                            R.string.auth_password, fields.password, onPassword,
                            keyboardType = KeyboardType.Password, enabled = !state.submitting,
                            check = AuthInput::checkPassword, hint = R.string.auth_password_rule,
                            onDone = submit,
                            submittedError = state.banner?.takeIf { it == AuthMessages.SHORT_PASSWORD },
                        )
                    }
                    state.banner?.takeUnless { it == AuthMessages.INVALID_EMAIL || it == AuthMessages.SHORT_PASSWORD }
                        ?.let { AuthError(it) }
                }
            }
        }
    }
}

@Composable
private fun AuthField(
    @StringRes labelRes: Int,
    value: String,
    onChange: (String) -> Unit,
    keyboardType: KeyboardType,
    enabled: Boolean,
    check: (String) -> String?,
    @StringRes hint: Int? = null,
    onDone: (() -> Unit)? = null,
    submittedError: String? = null,
) {
    val label = stringResource(labelRes)
    val colors = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    var blurred by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val password = keyboardType == KeyboardType.Password
    val error = submittedError ?: if (blurred && !focused && enabled) check(value) else null
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        TextField(
            value = value,
            onValueChange = onChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().onFocusChanged {
                if (focused && !it.isFocused) blurred = true
                focused = it.isFocused
            }.semantics { contentDescription = label },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = if (onDone == null) ImeAction.Next else ImeAction.Done,
                autoCorrectEnabled = false,
            ),
            keyboardActions = if (onDone == null) KeyboardActions.Default else KeyboardActions(onDone = { onDone() }),
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (password) {
                {
                    val action = stringResource(if (visible) R.string.auth_hide_password else R.string.auth_show_password)
                    TextButton(
                        onClick = { visible = !visible },
                        enabled = enabled,
                        modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)
                            .semantics { contentDescription = action },
                    ) {
                        Text(stringResource(if (visible) R.string.auth_hide else R.string.auth_show))
                    }
                }
            } else null,
            shape = MaterialTheme.shapes.medium,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                disabledContainerColor = colors.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
        )
        if (error != null) {
            AuthError(error)
        } else if (hint != null) {
            Text(stringResource(hint), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun AuthError(message: String) {
    val resource = when (message) {
        AuthMessages.INVALID_EMAIL -> R.string.auth_error_email
        AuthMessages.SHORT_PASSWORD -> R.string.auth_error_password
        AuthMessages.ALREADY_REGISTERED -> R.string.auth_error_registered
        AuthMessages.WRONG_CREDENTIALS -> R.string.auth_error_credentials
        AuthMessages.NETWORK -> R.string.auth_error_network
        AuthMessages.TOO_MANY -> R.string.auth_error_attempts
        AuthMessages.NOT_CONFIGURED -> R.string.market_cloud_unavailable
        AuthMessages.DISPLAY_NAME_LONG -> R.string.auth_error_display_name
        AuthMessages.GENERIC -> R.string.auth_error_generic
        else -> null
    }
    Text(
        if (resource == null) message else stringResource(resource),
        style = MaterialTheme.typography.bodySmall,
        color = LikeRed,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun CloudUnavailable(onBack: () -> Unit, modifier: Modifier) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(formPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Canvas(Modifier.size(32.dp)) {
                val unit = size.width / 32f
                val cloud = Path().apply {
                    moveTo(9f * unit, 24f * unit)
                    cubicTo(1f * unit, 24f * unit, 2f * unit, 13f * unit, 9f * unit, 13f * unit)
                    cubicTo(10f * unit, 5f * unit, 23f * unit, 4f * unit, 24f * unit, 14f * unit)
                    cubicTo(31f * unit, 13f * unit, 32f * unit, 24f * unit, 24f * unit, 24f * unit)
                    close()
                }
                drawPath(cloud, muted, style = Stroke(width = 1.5.dp.toPx()))
            }
            Text(stringResource(R.string.market_cloud_unavailable), textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.auth_cloud_guest_note),
                style = MaterialTheme.typography.bodySmall,
                color = muted,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                Text(stringResource(R.string.auth_back))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760, name = "ログイン")
@Composable
private fun AuthPreview() {
    MemoryMartTheme { AuthScreen(true, AuthFormState(), {}, {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760, name = "新規登録")
@Composable
private fun AuthSignUpPreview() {
    MemoryMartTheme { AuthScreen(true, AuthFormState(mode = AuthMode.SignUp), {}, {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760, name = "クラウド未設定")
@Composable
private fun AuthUnavailablePreview() {
    MemoryMartTheme { AuthScreen(false, AuthFormState(), {}, {}, {}, {}, {}, {}) }
}
