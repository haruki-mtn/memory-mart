package jp.ac.memorymart.domain.model

import java.io.File

enum class MemoryCategory {
    DRINK,
    SNACK,
    CAN,
    DELIVERY,
}

/** ラベルに描く、記憶ごとの小さな図案。ベースは棚（カテゴリ）で決まる。 */
enum class PackageMotif {
    ORANGE,
    CRESCENT_STAR,
    UMBRELLA,
    TOAST,
    BUNTING,
    SPEECH_BUBBLE_EMPTY,
    POT,
    KEY,
    HOURGLASS,
    ENVELOPE,
    SPROUT,
    SNOWFLAKE,
    FIREWORK,
    BICYCLE,
    TV,
    BELL,
    MEDAL,
    WATCH,
    HEART,
    CAPSULE,
}

enum class DeliveryStatus {
    IN_TRANSIT,
    NOT_SHIPPED,
}

data class DeliveryInfo(
    val to: String,
    val status: DeliveryStatus,
)

data class DialogueEntry(
    val question: String,
    val answer: String,
    val hasRecord: Boolean,
)

/** 記憶詳細の写真。画像ファイルが無くても、キャプションだけで表示できる。 */
data class MemoryPhoto(
    val resName: String,
    val caption: String,
    val localFile: File? = null,
)

data class Memory(
    val id: String,
    val category: MemoryCategory,
    val motif: PackageMotif,
    val title: String,
    val recordNo: String,
    val recorderProfile: String,
    val place: String,
    val tags: List<String>,
    val recordedAt: String,
    val summary: String,
    val background: String,
    /** 原材料名。記録に残っている要素を、比重の大きい順に並べる。 */
    val ingredients: List<String>,
    /** 「一部に〇〇を含む」の〇〇。記録された感情を1つ。 */
    val containsNote: String,
    val photos: List<MemoryPhoto>,
    val audioCaption: String?,
    val dialogue: List<DialogueEntry>,
    val letterBody: String? = null,
    /** お届け物の伝票。DELIVERY の記憶だけが持つ。 */
    val delivery: DeliveryInfo? = null,
    /**
     * 音声の content URI。初期版は null（音は出さない）。
     * TODO: 本物の音声に差し替えるときは、ここに URI を入れる。
     */
    val audioUri: String? = null,
)

data class SoldOutItem(
    val id: String,
    val title: String,
    /** 空の輪郭として描くパッケージ。母の声はスープ缶、祖父の笑い声はガラスの小瓶。 */
    val category: MemoryCategory,
)
