package jp.ac.memorymart.data.memory

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.domain.RecordNumbers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * 本人の記憶だけを購読する。端末のキャッシュも含むので、保存直後に一覧へ出る。
 * 並びは新しい順。サーバー時刻がまだ無い書き込みは、先頭に置く。
 */
class FirestoreUserMemoryRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : UserMemoryRepository {
    private val _memories = MutableStateFlow<List<UserMemory>>(emptyList())
    override val memories: StateFlow<List<UserMemory>> = _memories.asStateFlow()

    private var registration: ListenerRegistration? = null
    private var watchingUid: String? = null

    private val authListener = FirebaseAuth.AuthStateListener { firebase ->
        watch(firebase.currentUser?.uid)
    }

    init {
        auth.addAuthStateListener(authListener)
        watch(auth.currentUser?.uid)
    }

    override suspend fun create(draft: MemoryDraft): UserMemory {
        val uid = auth.currentUser?.uid ?: throw MemorySaveException("ログインが必要です。")
        val id = UUID.randomUUID().toString()
        val local = UserMemory(
            id = id,
            ownerUid = uid,
            category = draft.category,
            motif = draft.motif,
            title = draft.title.trim(),
            summary = draft.summary.trim(),
            background = draft.background?.trim()?.ifEmpty { null },
            recordedYear = draft.recordedYear,
            recordedMonth = draft.recordedMonth,
            place = draft.place?.trim()?.ifEmpty { null },
            companions = draft.companions?.trim()?.ifEmpty { null },
            feeling = draft.feeling?.trim()?.ifEmpty { null },
            keywords = draft.keywords,
            deliveryTo = draft.deliveryTo?.trim()?.ifEmpty { null },
            handedOver = if (draft.category == MemoryCategory.DELIVERY) draft.handedOver == true else null,
            recordNo = RecordNumbers.from(draft.recordedYear, id),
            createdAtMillis = null,
        )
        _memories.value = listOf(local) + _memories.value.filter { it.id != id }
        return try {
            firestore.collection("users").document(uid).collection("memories").document(id)
                .set(MemoryDocument.payload(uid, id, draft))
                .await()
            local
        } catch (cancelled: CancellationException) {
            _memories.value = _memories.value.filter { it.id != id }
            throw cancelled
        } catch (error: Exception) {
            _memories.value = _memories.value.filter { it.id != id }
            throw MemorySaveException(error.toSaveMessage())
        }
    }

    override suspend fun delete(memoryId: String) {
        val uid = auth.currentUser?.uid ?: throw MemorySaveException("ログインが必要です。")
        val previous = _memories.value
        _memories.value = previous.filter { it.id != memoryId }
        try {
            firestore.collection("users").document(uid).collection("memories").document(memoryId)
                .delete()
                .await()
        } catch (cancelled: CancellationException) {
            _memories.value = previous
            throw cancelled
        } catch (error: Exception) {
            _memories.value = previous
            throw MemorySaveException(error.toSaveMessage())
        }
    }

    private fun watch(uid: String?) {
        if (uid == watchingUid && registration != null) return
        registration?.remove()
        registration = null
        watchingUid = uid
        if (uid == null) {
            _memories.value = emptyList()
            return
        }
        registration = firestore.collection("users").document(uid).collection("memories")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                _memories.value = snapshot.documents
                    .mapNotNull { document ->
                        val decoded = MemoryDocument.decode(document.id, document.data ?: return@mapNotNull null)
                        decoded?.copy(createdAtMillis = millis(document.get("createdAt")))
                    }
                    .sortedByDescending { it.createdAtMillis ?: Long.MAX_VALUE }
            }
    }

    private fun millis(value: Any?): Long? {
        val timestamp = value as? com.google.firebase.Timestamp ?: return null
        return timestamp.toDate().time
    }
}

private fun Throwable.toSaveMessage(): String {
    val code = (this as? FirebaseFirestoreException)?.code
    return when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
        FirebaseFirestoreException.Code.CANCELLED,
        -> "ネットワークに接続できません。"
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "記憶を預けられませんでした。"
        else -> "うまくいきませんでした。"
    }
}
