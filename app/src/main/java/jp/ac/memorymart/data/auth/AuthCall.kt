package jp.ac.memorymart.data.auth

sealed interface AuthCall {
    data object Success : AuthCall

    data class Failure(val message: String) : AuthCall
}
