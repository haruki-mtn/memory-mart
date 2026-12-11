package jp.ac.memorymart.data

import android.content.Context
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthCurrentUserProvider
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.CurrentUserProvider
import jp.ac.memorymart.data.auth.FirebaseAuthRepository
import jp.ac.memorymart.data.auth.UnavailableAuthRepository
import jp.ac.memorymart.data.dialogue.DialogueAnswer
import jp.ac.memorymart.data.dialogue.DialogueProvider
import jp.ac.memorymart.data.dialogue.RecordedDialogueProvider
import jp.ac.memorymart.data.dialogue.StaticDialogueProvider
import jp.ac.memorymart.data.memory.FirestoreUserMemoryRepository
import jp.ac.memorymart.data.memory.UnavailableUserMemoryRepository
import jp.ac.memorymart.data.memory.UserMemoryRepository
import jp.ac.memorymart.data.repository.ApiPostRepository
import jp.ac.memorymart.data.repository.CommentRepository
import jp.ac.memorymart.data.repository.InMemoryNotificationRepository
import jp.ac.memorymart.data.repository.InMemoryPostRepository
import jp.ac.memorymart.data.repository.InMemorySearchHistoryRepository
import jp.ac.memorymart.data.repository.MemoryRepository
import jp.ac.memorymart.data.repository.NotificationRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.ApiPostLabels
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
    val repository: MemoryRepository = SampleMemoryRepository

    val dialogueProvider: DialogueProvider = StaticDialogueProvider(repository)

    val recordedDialogue: DialogueProvider = RecordedDialogueProvider()

    private val marketStartedAt by lazy { System.currentTimeMillis() }
    private val marketStore by lazy {
        InMemoryPostRepository(
            repository, marketStartedAt, MarketSettings.SEED_MY_SAMPLE_POSTS, MarketSettings.SHOW_SAMPLE_POSTS,
        ).also { store ->
            store.updateCurrentSeller(currentUser.currentMe)
            CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
                currentUser.observeMe().collect(store::updateCurrentSeller)
            }
        }
    }
    private var marketPosts: PostRepository? = null
    val posts: PostRepository get() = marketPosts ?: marketStore
    val comments: CommentRepository get() = marketStore.comments
    internal val notifications: NotificationRepository by lazy {
        InMemoryNotificationRepository(
            marketStartedAt, MarketSettings.SEED_MY_SAMPLE_POSTS, MarketSettings.SHOW_SAMPLE_POSTS,
        )
    }
    internal val searchHistory = InMemorySearchHistoryRepository(MarketSettings.SHOW_SAMPLE_POSTS)
    private val localMarketDialogue = RecordedDialogueProvider { id ->
        posts.getRecord(id) ?: SamplePosts.record(id).takeIf { MarketSettings.SHOW_SAMPLE_POSTS }
    }
    val marketDialogue: DialogueProvider = object : DialogueProvider {
        override suspend fun answer(memoryId: String, question: String): DialogueAnswer {
            val post = posts.getPost(memoryId)
            if (post?.remote == null) return localMarketDialogue.answer(memoryId, question)
            val entry = post.memory.dialogue.firstOrNull { it.question == question }
                ?: return localMarketDialogue.answer(memoryId, question)
            return DialogueAnswer(entry.answer, entry.hasRecord)
        }
    }

    var firebaseEnabled: Boolean = false
        private set

    var auth: AuthRepository = UnavailableAuthRepository()
        private set

    internal var currentUser: CurrentUserProvider =
        AuthCurrentUserProvider(auth, false, SamplePosts.currentSeller.displayName)
        private set

    val userMemories: UserMemoryRepository by lazy {
        if (firebaseEnabled) FirestoreUserMemoryRepository() else UnavailableUserMemoryRepository()
    }

    private var installed = false

    fun install(context: Context) {
        if (installed) return
        firebaseEnabled = CloudConfig.isFirebaseReady(context)
        if (firebaseEnabled) {
            auth = FirebaseAuthRepository()
        }
        currentUser = AuthCurrentUserProvider(auth, firebaseEnabled, context.getString(R.string.market_comment_me))
        marketPosts = ApiPostRepository(
            local = marketStore,
            configured = firebaseEnabled,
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
