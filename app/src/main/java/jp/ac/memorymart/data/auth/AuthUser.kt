package jp.ac.memorymart.data.auth

data class AuthUser(
    val uid: String,
    val displayName: String?,
    val userId: String? = null,
)
