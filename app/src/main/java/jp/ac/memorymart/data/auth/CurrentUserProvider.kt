package jp.ac.memorymart.data.auth

import jp.ac.memorymart.domain.model.Seller
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal interface CurrentUserProvider {
    val currentMe: Seller
    fun observeMe(): Flow<Seller>
}

internal class AuthCurrentUserProvider(
    private val auth: AuthRepository,
    private val enabled: Boolean,
    private val guestName: String,
) : CurrentUserProvider {
    override val currentMe: Seller get() = sellerFor(auth.currentUser.value)

    override fun observeMe(): Flow<Seller> = auth.currentUser.map(::sellerFor).distinctUntilChanged()

    private fun sellerFor(user: AuthUser?): Seller {
        val name = user?.displayName?.takeIf { enabled }?.trim()?.takeIf { it.isNotEmpty() }
        return currentUserSeller(name ?: guestName)
    }
}

internal fun currentUserSeller(displayName: String = "あなた"): Seller =
    Seller("me", displayName, "", isMe = true)
