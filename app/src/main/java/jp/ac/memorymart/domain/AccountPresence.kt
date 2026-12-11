package jp.ac.memorymart.domain

import jp.ac.memorymart.data.auth.AuthUser

object AccountPresence {
    /**
     * 入店画面の「○○さん」。
     * 表示名が空なら、メールの @ より前。それも無ければ「アカウント」。
     */
    fun visitorName(user: AuthUser): String {
        val named = user.displayName?.trim().orEmpty()
        if (named.isNotEmpty()) return named
        val local = user.email?.substringBefore('@')?.trim().orEmpty()
        if (local.isNotEmpty()) return local
        return "アカウント"
    }
}
