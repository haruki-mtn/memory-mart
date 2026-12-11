package jp.ac.memorymart.domain

import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif

data class MotifChoice(
    val motif: PackageMotif,
    val label: String,
)

object ShelfMotifs {
    fun of(category: MemoryCategory): List<MotifChoice> = when (category) {
        MemoryCategory.DRINK -> listOf(
            MotifChoice(PackageMotif.ORANGE, "夏"),
            MotifChoice(PackageMotif.UMBRELLA, "雨"),
            MotifChoice(PackageMotif.CRESCENT_STAR, "夜"),
            MotifChoice(PackageMotif.SNOWFLAKE, "雪"),
            MotifChoice(PackageMotif.FIREWORK, "花火"),
        )
        MemoryCategory.SNACK -> listOf(
            MotifChoice(PackageMotif.TOAST, "朝ごはん"),
            MotifChoice(PackageMotif.BICYCLE, "帰り道"),
            MotifChoice(PackageMotif.BUNTING, "お祭り"),
            MotifChoice(PackageMotif.TV, "家のひととき"),
            MotifChoice(PackageMotif.BELL, "学校"),
        )
        MemoryCategory.CAN -> listOf(
            MotifChoice(PackageMotif.SPEECH_BUBBLE_EMPTY, "言えなかった言葉"),
            MotifChoice(PackageMotif.POT, "家の味"),
            MotifChoice(PackageMotif.KEY, "新しい暮らし"),
            MotifChoice(PackageMotif.MEDAL, "がんばった日"),
            MotifChoice(PackageMotif.WATCH, "大切なもの"),
        )
        MemoryCategory.DELIVERY -> listOf(
            MotifChoice(PackageMotif.HOURGLASS, "未来へ"),
            MotifChoice(PackageMotif.ENVELOPE, "手紙"),
            MotifChoice(PackageMotif.SPROUT, "これから"),
            MotifChoice(PackageMotif.HEART, "ありがとう"),
            MotifChoice(PackageMotif.CAPSULE, "タイムカプセル"),
        )
    }

    fun label(category: MemoryCategory, motif: PackageMotif): String? =
        of(category).firstOrNull { it.motif == motif }?.label
}
