package jp.ac.memorymart.data.memory

import com.google.firebase.firestore.FieldValue
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.domain.RecordNumbers

/**
 * Firestore の Map と [UserMemory] を、フィールド名を書いて変換する。
 * toObject は使わない。本文やパスはログに出さない。
 */
object MemoryDocument {
    const val STATUS_READY = "ready"
    const val VISIBILITY_PRIVATE = "private"
    const val SCHEMA_VERSION = 1

    fun payload(uid: String, id: String, draft: MemoryDraft): Map<String, Any> {
        val recordNo = RecordNumbers.from(draft.recordedYear, id)
        val fields = linkedMapOf<String, Any?>(
            "ownerUid" to uid,
            "category" to draft.category.name,
            "markId" to draft.motif.name,
            "title" to draft.title.trim(),
            "summary" to draft.summary.trim(),
            "recordedYear" to draft.recordedYear,
            "recordedMonth" to draft.recordedMonth,
            "keywords" to draft.keywords,
            "photos" to emptyList<Map<String, Any>>(),
            "audio" to null,
            "status" to STATUS_READY,
            "recordNo" to recordNo,
            "visibility" to VISIBILITY_PRIVATE,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
            "schemaVersion" to SCHEMA_VERSION,
        )
        putText(fields, "background", draft.background)
        putText(fields, "place", draft.place)
        putText(fields, "companions", draft.companions)
        putText(fields, "feeling", draft.feeling)
        if (draft.category == MemoryCategory.DELIVERY) {
            fields["deliveryTo"] = draft.deliveryTo?.trim().orEmpty()
            fields["handedOver"] = draft.handedOver == true
        }
        @Suppress("UNCHECKED_CAST")
        return fields as Map<String, Any>
    }

    fun decode(id: String, data: Map<String, Any?>): UserMemory? {
        val category = enumOrNull<MemoryCategory>(data["category"] as? String) ?: return null
        val motif = enumOrNull<PackageMotif>(data["markId"] as? String) ?: return null
        val title = data["title"] as? String ?: return null
        val summary = data["summary"] as? String ?: return null
        val year = (data["recordedYear"] as? Number)?.toInt() ?: return null
        val month = (data["recordedMonth"] as? Number)?.toInt() ?: return null
        val recordNo = data["recordNo"] as? String ?: return null
        val ownerUid = data["ownerUid"] as? String ?: return null
        val keywords = (data["keywords"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        return UserMemory(
            id = id,
            ownerUid = ownerUid,
            category = category,
            motif = motif,
            title = title,
            summary = summary,
            background = data["background"] as? String,
            recordedYear = year,
            recordedMonth = month,
            place = data["place"] as? String,
            companions = data["companions"] as? String,
            feeling = data["feeling"] as? String,
            keywords = keywords,
            deliveryTo = data["deliveryTo"] as? String,
            handedOver = data["handedOver"] as? Boolean,
            recordNo = recordNo,
            createdAtMillis = null,
        )
    }

    private fun putText(fields: MutableMap<String, Any?>, key: String, value: String?) {
        val trimmed = value?.trim().orEmpty()
        if (trimmed.isNotEmpty()) fields[key] = trimmed
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? {
        if (name.isNullOrBlank()) return null
        return enumValues<T>().firstOrNull { it.name == name }
    }
}
