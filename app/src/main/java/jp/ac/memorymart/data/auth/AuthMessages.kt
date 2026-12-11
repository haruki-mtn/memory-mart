package jp.ac.memorymart.data.auth

/**
 * 認証エラーを、短い日本語にする。
 * メールが未登録かどうかなど、原因の特定につながる文言は出さない。
 * 例外の本文は使わない（メールアドレスが含まれることがある）。
 */
object AuthMessages {
    const val INVALID_EMAIL = "メールの形式が正しくありません。"
    const val SHORT_PASSWORD = "パスワードが短すぎます。"
    const val ALREADY_REGISTERED = "すでに登録されています。"
    const val WRONG_CREDENTIALS = "メールアドレスかパスワードが違います。"
    const val NETWORK = "ネットワークに接続できません。"
    const val TOO_MANY = "試行回数が多すぎます。"
    const val NOT_CONFIGURED = "クラウド機能は、まだ設定されていません。"
    const val DISPLAY_NAME_LONG = "表示名は12文字までです。"
    const val RESET_SENT = "再設定のメールを送りました。"
    const val GENERIC = "うまくいきませんでした。"

    fun fromCode(code: String?): String = when (code) {
        "ERROR_INVALID_EMAIL" -> INVALID_EMAIL
        "ERROR_WEAK_PASSWORD" -> SHORT_PASSWORD
        "ERROR_EMAIL_ALREADY_IN_USE",
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL",
        -> ALREADY_REGISTERED
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND",
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        "ERROR_USER_DISABLED",
        -> WRONG_CREDENTIALS
        "ERROR_NETWORK_REQUEST_FAILED" -> NETWORK
        "ERROR_TOO_MANY_REQUESTS" -> TOO_MANY
        "ERROR_OPERATION_NOT_ALLOWED" -> NOT_CONFIGURED
        else -> GENERIC
    }
}
