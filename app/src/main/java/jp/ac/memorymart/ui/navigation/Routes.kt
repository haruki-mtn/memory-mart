package jp.ac.memorymart.ui.navigation

import android.net.Uri

object Routes {
    const val Entrance = "entrance"
    const val Market = "market"
    const val Home = "market/home"
    const val Search = "market/search"
    const val Notices = "market/notices"
    const val Profile = "market/profile"
    const val MyPosts = "profile/posts"
    const val LikedPosts = "profile/likes"
    const val About = "profile/about"
    const val NoticeDetail = "notice/{noticeId}"
    const val NewPost = "post/new"
    const val PostComplete = "post/{postId}/complete"
    const val CommentFocusArgument = "focusInput"
    const val Comments = "post/{postId}/comments?focusInput={focusInput}"
    const val Seller = "seller/{sellerId}"
    const val Memory = "memory/{id}"
    const val Dialogue = "dialogue/{id}"
    const val SoldOut = "soldout/{id}"
    const val Auth = "auth"
    const val AuthStartSignUpArgument = "startSignUp"
    const val AuthDestination = "$Auth?$AuthStartSignUpArgument={$AuthStartSignUpArgument}"
    const val Account = "account"

    fun auth(startSignUp: Boolean = false): String =
        if (startSignUp) "$Auth?$AuthStartSignUpArgument=true" else Auth

    // TODO: QRコード連携を足すときは、読み取った商品IDで memory(id) を開く。読み取り自体はまだ作らない。
    fun memory(id: String): String = "memory/${Uri.encode(id)}"

    fun dialogue(id: String): String = "dialogue/${Uri.encode(id)}"

    fun soldOut(id: String): String = "soldout/$id"

    fun comments(postId: String, focusInput: Boolean = false): String =
        "post/${Uri.encode(postId)}/comments" + if (focusInput) "?$CommentFocusArgument=true" else ""

    fun postComplete(postId: String): String = "post/${Uri.encode(postId)}/complete"

    fun seller(sellerId: String): String = "seller/${Uri.encode(sellerId)}"

    fun notice(noticeId: String): String = "notice/${Uri.encode(noticeId)}"

}
