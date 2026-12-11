package jp.ac.memorymart.session

object SessionPolicy {
    /** 展示モードのときだけ。入店画面以外で、この時間なにも触らなければセッションを捨てて入店へ戻す。 */
    const val IDLE_TIMEOUT_MS = 90_000L

    const val DRAFT_MAX_LENGTH = 140

    /** 個人の端末（exhibitionMode = false）では、無操作でも入店画面へ戻さない。 */
    fun idleResetEnabled(exhibitionMode: Boolean): Boolean = exhibitionMode
}
