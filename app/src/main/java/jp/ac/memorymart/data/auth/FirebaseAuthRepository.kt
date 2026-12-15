package jp.ac.memorymart.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import jp.ac.memorymart.data.api.MemoryApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * メールとパスワードで Firebase Authentication に接続する。
 * 登録に成功すると、その場でログイン状態になる。
 * トークン、メールアドレス、パスワードはログに出さない。
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _currentUser = MutableStateFlow(auth.currentUser?.takeUnless { it.isAnonymous }?.toAuthUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private var lastFirebaseUid = auth.currentUser?.uid
    private val sessionRevisionState = MutableStateFlow(0L)
    internal val sessionRevision = sessionRevisionState.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener {
        scope.launch { firebaseSignInMutex.withLock { publish() } }
    }

    init {
        auth.addAuthStateListener(listener)
        auth.currentUser?.takeUnless { it.isAnonymous }?.let(::loadProfile)
    }

    override suspend fun signUp(email: String, password: String, displayName: String): AuthCall {
        AuthInput.checkSignUp(email, password, displayName)?.let { return AuthCall.Failure(it) }
        return runAuth {
            firebaseSignInMutex.withLock {
                withContext(NonCancellable) {
                    val user = checkNotNull(auth.createUserWithEmailAndPassword(email.trim(), password).await().user)
                    try {
                        val request = UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()
                        user.updateProfile(request).await()
                        checkNotNull(user.getIdToken(true).await().token)
                    } catch (error: Exception) {
                        auth.signOut()
                        throw error
                    }
                    publish()
                    loadProfile(user)
                }
            }
        }
    }

    override suspend fun signIn(email: String, password: String): AuthCall {
        AuthInput.checkSignIn(email, password)?.let { return AuthCall.Failure(it) }
        return runAuth {
            firebaseSignInMutex.withLock {
                withContext(NonCancellable) { auth.signInWithEmailAndPassword(email.trim(), password).await() }
                publish()
                auth.currentUser?.let(::loadProfile)
            }
        }
    }

    override suspend fun signOut() {
        firebaseSignInMutex.withLock {
            auth.signOut()
            publish()
        }
    }

    override suspend fun sendPasswordReset(email: String): AuthCall {
        AuthInput.checkEmail(email)?.let { return AuthCall.Failure(it) }
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            AuthCall.Success
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // 未登録かどうかを知らせない。届かなければ、利用者がアドレスを確かめる。
            if (error.authCode() == "ERROR_USER_NOT_FOUND") {
                AuthCall.Success
            } else {
                AuthCall.Failure(AuthMessages.fromCode(error.authCode()))
            }
        }
    }

    private fun publish() {
        val firebaseUser = auth.currentUser
        val user = firebaseUser?.takeUnless { it.isAnonymous }?.toAuthUser()
        val changed = _currentUser.value?.uid != user?.uid ||
            (lastFirebaseUid != null && lastFirebaseUid != firebaseUser?.uid)
        lastFirebaseUid = firebaseUser?.uid
        if (changed) sessionRevisionState.value++
        _currentUser.value = if (changed) user else user?.copy(userId = _currentUser.value?.userId)
    }

    private fun loadProfile(user: FirebaseUser) {
        val revision = sessionRevision.value
        scope.launch {
            val profile = try {
                MemoryApi.getCurrentUser(user)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                return@launch
            }
            firebaseSignInMutex.withLock {
                val current = _currentUser.value
                if (revision == sessionRevision.value && current?.uid == user.uid) {
                    _currentUser.value = current.copy(userId = profile.userId)
                }
            }
        }
    }

    private suspend fun runAuth(block: suspend () -> Unit): AuthCall {
        return try {
            block()
            AuthCall.Success
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            AuthCall.Failure(AuthMessages.fromCode(error.authCode()))
        }
    }
}

internal val firebaseSignInMutex = Mutex()

private fun FirebaseUser.toAuthUser(): AuthUser {
    return AuthUser(
        uid = uid,
        email = email,
        displayName = displayName?.takeIf { it.isNotBlank() },
    )
}

private fun Throwable.authCode(): String? = (this as? FirebaseAuthException)?.errorCode
