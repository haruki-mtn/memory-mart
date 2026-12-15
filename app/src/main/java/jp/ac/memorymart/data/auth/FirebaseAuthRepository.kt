package jp.ac.memorymart.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import jp.ac.memorymart.data.api.MemoryApi
import jp.ac.memorymart.domain.model.DisplayName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) : AuthRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val signInMutex = Mutex()
    private val _currentUser = MutableStateFlow(auth.currentUser?.anonymousAccount())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    private val sessionRevisionState = MutableStateFlow(0L)
    internal val sessionRevision = sessionRevisionState.asStateFlow()

    init {
        if (auth.currentUser?.isAnonymous == false) auth.signOut()
        auth.addAuthStateListener {
            scope.launch {
                signInMutex.withLock {
                    val previous = _currentUser.value
                    if (previous != null && auth.currentUser?.anonymousAccount()?.uid != previous.uid) {
                        sessionRevisionState.value++
                        _currentUser.value = null
                    }
                }
            }
        }
        auth.currentUser?.let { user ->
            if (_currentUser.value != null) loadProfile(user)
        }
    }

    override suspend fun signIn(displayName: String): Boolean {
        val name = DisplayName.normalize(displayName) ?: return false
        return try {
            signInMutex.withLock {
                if (_currentUser.value?.uid == auth.currentUser?.uid && _currentUser.value != null) {
                    return@withLock true
                }
                withContext(NonCancellable) {
                    val user = auth.anonymousUser()
                    if (user.displayName != name) {
                        val profile = UserProfileChangeRequest.Builder().setDisplayName(name).build()
                        user.updateProfile(profile).await()
                    }
                    checkNotNull(user.getIdToken(true).await().token)
                    check(auth.currentUser?.uid == user.uid)
                    val previous = _currentUser.value
                    if (previous != null && previous.uid != user.uid) sessionRevisionState.value++
                    _currentUser.value = AuthUser(user.uid, name)
                    loadProfile(user)
                    true
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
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
            signInMutex.withLock {
                val current = _currentUser.value
                if (revision == sessionRevision.value && current?.uid == user.uid) {
                    _currentUser.value = current.copy(userId = profile.userId)
                }
            }
        }
    }
}

private suspend fun FirebaseAuth.anonymousUser(): FirebaseUser {
    val existing = currentUser
    if (existing?.isAnonymous == true) return existing
    if (existing != null) signOut()
    return checkNotNull(signInAnonymously().await().user?.takeIf { it.isAnonymous })
}

private fun FirebaseUser.anonymousAccount(): AuthUser? {
    val name = displayName?.let(DisplayName::normalize) ?: return null
    return if (isAnonymous) AuthUser(uid, name) else null
}
