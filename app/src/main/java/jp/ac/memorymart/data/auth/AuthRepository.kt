package jp.ac.memorymart.data.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>

    suspend fun signIn(displayName: String): Boolean
}
