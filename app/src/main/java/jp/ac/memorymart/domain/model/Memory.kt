package jp.ac.memorymart.domain.model

import java.io.File

/** 図案に対応する Canvas の輪郭。 */
enum class PackageShape { BOTTLE, POUCH, CAN, BOX }

enum class PackageMotif(val packageShape: PackageShape) {
    ORANGE(PackageShape.BOTTLE),
    CRESCENT_STAR(PackageShape.BOTTLE),
    UMBRELLA(PackageShape.BOTTLE),
    TOAST(PackageShape.POUCH),
    BUNTING(PackageShape.POUCH),
    SPEECH_BUBBLE_EMPTY(PackageShape.CAN),
    POT(PackageShape.CAN),
    KEY(PackageShape.CAN),
    HOURGLASS(PackageShape.BOX),
    ENVELOPE(PackageShape.BOX),
    SPROUT(PackageShape.BOX),
    SNOWFLAKE(PackageShape.BOTTLE),
    FIREWORK(PackageShape.BOTTLE),
    BICYCLE(PackageShape.POUCH),
    TV(PackageShape.POUCH),
    BELL(PackageShape.POUCH),
    MEDAL(PackageShape.CAN),
    WATCH(PackageShape.CAN),
    HEART(PackageShape.BOX),
    CAPSULE(PackageShape.BOX),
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
)

data class SoldOutItem(
    val id: String,
    val title: String,
    /** 空の輪郭として描くパッケージ。母の声はスープ缶、祖父の笑い声はガラスの小瓶。 */
    val packageShape: PackageShape,
)
