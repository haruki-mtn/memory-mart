package jp.ac.memorymart.data.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Firebase が初期化されていないとき。画面は落ちず、クラウド機能だけを止める。 */
class UnavailableAuthRepository : AuthRepository {
    override val currentUser: StateFlow<AuthUser?> = MutableStateFlow(null)

    override suspend fun signUp(email: String, password: String, displayName: String): AuthCall {
        return AuthCall.Failure(AuthMessages.NOT_CONFIGURED)
    }

    override suspend fun signIn(email: String, password: String): AuthCall {
        return AuthCall.Failure(AuthMessages.NOT_CONFIGURED)
    }

    override suspend fun signOut() = Unit

    override suspend fun sendPasswordReset(email: String): AuthCall {
        return AuthCall.Failure(AuthMessages.NOT_CONFIGURED)
    }
}
