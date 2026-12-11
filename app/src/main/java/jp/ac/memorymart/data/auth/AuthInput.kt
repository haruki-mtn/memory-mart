package jp.ac.memorymart.data.auth

object AuthInput {
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_DISPLAY_NAME_LENGTH = 12

    fun checkEmail(email: String): String? {
        if (!isEmail(email.trim())) return AuthMessages.INVALID_EMAIL
        return null
    }

    fun checkPassword(password: String): String? {
        if (password.length < MIN_PASSWORD_LENGTH) return AuthMessages.SHORT_PASSWORD
        return null
    }

    fun checkDisplayName(name: String): String? {
        if (name.trim().length > MAX_DISPLAY_NAME_LENGTH) return AuthMessages.DISPLAY_NAME_LONG
        return null
    }

    fun checkSignIn(email: String, password: String): String? {
        return checkEmail(email) ?: checkPassword(password)
    }

    fun checkSignUp(email: String, password: String, displayName: String): String? {
        return checkEmail(email) ?: checkPassword(password) ?: checkDisplayName(displayName)
    }

    fun isEmail(value: String): Boolean {
        if (value.isEmpty() || value.length > 254) return false
        if (value.any { it.isWhitespace() }) return false
        if (value.contains("..")) return false
        val at = value.indexOf('@')
        if (at <= 0 || at != value.lastIndexOf('@')) return false
        val domain = value.substring(at + 1)
        val dot = domain.lastIndexOf('.')
        return dot > 0 && dot < domain.lastIndex
    }
}
