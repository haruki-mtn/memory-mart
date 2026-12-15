package jp.ac.memorymart.di

import android.content.Context
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthCurrentUserProvider
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.CurrentUserProvider
import jp.ac.memorymart.data.auth.FirebaseAuthRepository
import jp.ac.memorymart.data.auth.UnavailableAuthRepository
import jp.ac.memorymart.data.auth.currentUserSeller
import jp.ac.memorymart.data.dialogue.DialogueProvider
import jp.ac.memorymart.data.dialogue.RecordedDialogueProvider
import jp.ac.memorymart.data.repository.ApiPostRepository
import jp.ac.memorymart.data.repository.CommentRepository
import jp.ac.memorymart.data.repository.InMemoryNotificationRepository
import jp.ac.memorymart.data.repository.InMemoryPostRepository
import jp.ac.memorymart.data.repository.InMemorySearchHistoryRepository
import jp.ac.memorymart.data.repository.NotificationRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.mapper.ApiPostLabels
import jp.ac.memorymart.core.config.CloudConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Hilt は使わない。差し替えはここだけを見る。
 * [install] は setContent より前に、一度だけ呼ぶ。
 */
object AppGraph {
    private val marketStore by lazy {
        InMemoryPostRepository().also { store ->
            store.updateCurrentSeller(currentUser.currentMe)
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
                currentUser.observeMe().collect(store::updateCurrentSeller)
            }
        }
    }
    private var marketPosts: PostRepository? = null
    val posts: PostRepository get() = marketPosts ?: marketStore
    val comments: CommentRepository get() = marketStore.comments
    internal lateinit var notifications: NotificationRepository
        private set
    internal val searchHistory = InMemorySearchHistoryRepository()
    val marketDialogue: DialogueProvider = RecordedDialogueProvider { id ->
        posts.getPost(id)?.takeIf { it.remote != null }?.memory
    }

    var firebaseEnabled: Boolean = false
        private set

    var auth: AuthRepository = UnavailableAuthRepository()
        private set

    internal var currentUser: CurrentUserProvider =
        AuthCurrentUserProvider(auth, false, currentUserSeller().displayName)
        private set

    private var installed = false

    fun install(context: Context) {
        if (installed) return
        firebaseEnabled = CloudConfig.isFirebaseReady(context)
        if (firebaseEnabled) {
            auth = FirebaseAuthRepository()
        }
        currentUser = AuthCurrentUserProvider(auth, firebaseEnabled, context.getString(R.string.market_comment_me))
        notifications = InMemoryNotificationRepository(System.currentTimeMillis())
        marketPosts = ApiPostRepository(
            local = marketStore,
            configured = firebaseEnabled,
            currentUserId = { auth.currentUser.value?.userId },
            signedInOwner = { auth.currentUser.value?.uid },
            revision = (auth as? FirebaseAuthRepository)?.sessionRevision ?: MutableStateFlow(0L),
            labels = ApiPostLabels(
                context.getString(R.string.api_post_someone),
                context.getString(R.string.market_comment_me),
                context.getString(R.string.api_question_year),
                context.getString(R.string.api_question_emotion),
                context.getString(R.string.api_answer_year),
                context.getString(R.string.api_answer_emotion),
            ),
        )
        if (auth is FirebaseAuthRepository) {
            val revisions = (auth as FirebaseAuthRepository).sessionRevision
            var lastRevision = revisions.value
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
                revisions.collect { revision ->
                    if (revision != lastRevision) searchHistory.clear()
                    lastRevision = revision
                }
            }
        }
        installed = true
    }
}
