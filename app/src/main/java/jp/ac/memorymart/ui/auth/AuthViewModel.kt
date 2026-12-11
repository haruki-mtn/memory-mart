package jp.ac.memorymart.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.data.AppGraph
import jp.ac.memorymart.data.auth.AuthCall
import jp.ac.memorymart.data.auth.AuthInput
import jp.ac.memorymart.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    SignIn,
    SignUp,
}

data class AuthFields(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
)

data class AuthFormState(
    val mode: AuthMode = AuthMode.SignIn,
    val signIn: AuthFields = AuthFields(),
    val signUp: AuthFields = AuthFields(),
    val submitting: Boolean = false,
    val banner: String? = null,
) {
    val fields: AuthFields get() = if (mode == AuthMode.SignIn) signIn else signUp
}

class AuthViewModel private constructor(
    private val repository: AuthRepository,
    initialMode: AuthMode,
) : ViewModel() {
    constructor(repository: AuthRepository) : this(repository, AuthMode.SignIn)
    constructor() : this(AuthMode.SignIn)
    internal constructor(initialMode: AuthMode) : this(AppGraph.auth, initialMode)

    private val _state = MutableStateFlow(AuthFormState(mode = initialMode))
    val state: StateFlow<AuthFormState> = _state.asStateFlow()

    fun onMode(mode: AuthMode) {
        _state.update { if (it.submitting) it else it.copy(mode = mode, banner = null) }
    }

    fun onEmail(value: String) {
        editFields { it.copy(email = value) }
    }

    fun onPassword(value: String) {
        editFields { it.copy(password = value) }
    }

    fun onDisplayName(value: String) {
        editFields { it.copy(displayName = value.take(AuthInput.MAX_DISPLAY_NAME_LENGTH)) }
    }

    private fun editFields(edit: (AuthFields) -> AuthFields) {
        _state.update { form ->
            when {
                form.submitting -> form
                form.mode == AuthMode.SignIn -> form.copy(signIn = edit(form.signIn), banner = null)
                else -> form.copy(signUp = edit(form.signUp), banner = null)
            }
        }
    }

    fun submit(onSuccess: () -> Unit) {
        val current = _state.value
        if (current.submitting) return
        _state.update { it.copy(submitting = true, banner = null) }
        val fields = current.fields
        viewModelScope.launch {
            val result = when (current.mode) {
                AuthMode.SignIn -> repository.signIn(fields.email, fields.password)
                AuthMode.SignUp -> repository.signUp(fields.email, fields.password, fields.displayName)
            }
            when (result) {
                AuthCall.Success -> {
                    _state.update { it.copy(submitting = false) }
                    onSuccess()
                }
                is AuthCall.Failure -> _state.update { it.copy(submitting = false, banner = result.message) }
            }
        }
    }
}
