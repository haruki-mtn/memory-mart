package jp.ac.memorymart.data.auth

import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>

    suspend fun signUp(email: String, password: String, displayName: String): AuthCall

    suspend fun signIn(email: String, password: String): AuthCall

    suspend fun signOut()

    suspend fun sendPasswordReset(email: String): AuthCall
}
