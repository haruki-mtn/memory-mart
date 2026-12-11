package jp.ac.memorymart.data.memory

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * ログイン時に、本人の users/{uid} を作る、または表示名だけを更新する。
 * createdAt は作成時だけサーバー時刻を書く。
 */
class FirestoreUserDirectory(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    suspend fun upsert(uid: String, displayName: String) {
        val name = displayName.trim().take(12)
        val ref = firestore.collection("users").document(uid)
        val existing = ref.get().await()
        if (existing.exists()) {
            ref.update("displayName", name).await()
        } else {
            ref.set(
                mapOf(
                    "displayName" to name,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }
}
